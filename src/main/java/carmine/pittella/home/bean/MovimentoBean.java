package carmine.pittella.home.bean;

import carmine.pittella.home.exception.BadRequestException;
import carmine.pittella.home.mapper.MovimentoMapper;
import carmine.pittella.home.model.dto.MovimentoDto;
import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.dto.response.ImportResultDto;
import carmine.pittella.home.model.entity.*;
import carmine.pittella.home.model.enums.TipologiaEnum;
import carmine.pittella.home.model.excel.EsitoLetturaExcel;
import carmine.pittella.home.model.excel.RigaExcel;
import carmine.pittella.home.repository.CategoriaRepository;
import carmine.pittella.home.repository.ContoRepository;
import carmine.pittella.home.repository.HashtagRepository;
import carmine.pittella.home.repository.MovimentoRepository;
import carmine.pittella.home.repository.MovimentoRepository.ChiaveMovimento;
import carmine.pittella.home.service.ExcelReaderService;
import carmine.pittella.home.service.MovimentoService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@ApplicationScoped
@RequiredArgsConstructor
public class MovimentoBean implements MovimentoService {

    private final MovimentoMapper movimentoMapper;
    private final MovimentoRepository movimentoRepository;
    private final ContoRepository contoRepository;
    private final CategoriaRepository categoriaRepository;
    private final HashtagRepository hashtagRepository;
    private final ExcelReaderService excelReaderService;

    @Override
    public List<MovimentoDto> cerca (Long idUtente, MovimentiFilterRequestDto filtro) {
        return movimentoMapper.toDtoList(movimentoRepository.cerca(idUtente, filtro));
    }

    @Override
    @Transactional
    public ImportResultDto importaExcel (Long idUtente, FileUpload file) {
        if (file == null || file.uploadedFile() == null) {
            throw new BadRequestException("IMPORT_MOVIMENTI", "Nessun file caricato (campo multipart 'file')");
        }
        if (file.fileName() == null || !file.fileName().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            throw new BadRequestException("IMPORT_MOVIMENTI", "Il file deve essere un Excel .xlsx");
        }

        EsitoLetturaExcel esito = excelReaderService.leggiMovimenti(file.uploadedFile());
        List<RigaExcel> righe = esito.righe();
        if (righe.isEmpty()) {
            throw new BadRequestException("IMPORT_MOVIMENTI", String.format("Il file %s non contiene movimenti validi", file.fileName()));
        }

        UtenteEntity utente = movimentoRepository.getEntityManager().getReference(UtenteEntity.class, idUtente);

        // anagrafiche dell'utente già presenti, indicizzate per nome: quelle mancanti vengono create al volo
        Map<String, ContoEntity> conti = this.indicizza(contoRepository.findByUtente(idUtente), ContoEntity::getDescrizione);
        Map<String, CategoriaEntity> categorie = this.indicizza(categoriaRepository.findByUtente(idUtente), CategoriaEntity::getCategoria);
        Map<String, HashtagEntity> hashtag = this.indicizza(hashtagRepository.findByUtente(idUtente), HashtagEntity::getHashtag);

        // movimenti già salvati nel periodo del file: una sola query invece di una per riga
        LocalDate dal = righe.stream().map(RigaExcel::data).min(LocalDate::compareTo).orElseThrow();
        LocalDate al = righe.stream().map(RigaExcel::data).max(LocalDate::compareTo).orElseThrow();
        Set<ChiaveMovimento> esistenti = new HashSet<>(movimentoRepository.chiaviNelPeriodo(idUtente, dal, al));

        int importati = 0;
        int duplicati = 0;

        for (RigaExcel riga : righe) {
            ContoEntity conto = conti.computeIfAbsent(riga.conto(), nome -> this.persisti(new ContoEntity(utente, nome)));

            CategoriaEntity categoria = riga.categoria() == null
                    ? null
                    : categorie.computeIfAbsent(riga.categoria(), nome -> this.persisti(new CategoriaEntity(utente, nome)));

            HashtagEntity tag = riga.hashtag() == null
                    ? null
                    : hashtag.computeIfAbsent(riga.hashtag(), nome -> this.persisti(new HashtagEntity(utente, nome)));

            ChiaveMovimento chiave = new ChiaveMovimento(conto.getId(), riga.data(), riga.importo(), riga.titolo(), categoria == null ? null : categoria.getId());
            if (!esistenti.add(chiave)) {
                duplicati++;
                continue;
            }

            MovimentoEntity movimento = new MovimentoEntity();
            movimento.setUtente(utente);
            movimento.setData(riga.data());
            movimento.setImporto(riga.importo());
            movimento.setTipologia(riga.importo().signum() < 0 ? TipologiaEnum.USCITA : TipologiaEnum.ENTRATA);
            movimento.setTitolo(riga.titolo());
            movimento.setCommento(riga.commento());
            movimento.setConto(conto);
            movimento.setCategoria(categoria);
            movimento.setHashtag(tag);
            movimentoRepository.persist(movimento);
            importati++;
        }

        ImportResultDto risultato = new ImportResultDto(file.fileName(), righe.size() + esito.scartate(),
                importati, duplicati, esito.scartate());
        log.info("Import completato: {}", risultato);
        return risultato;
    }


    /*========================== PRIVATE ==========================*/

    private <E> Map<String, E> indicizza (List<E> entities, Function<E, String> nome) {
        return entities.stream().collect(Collectors.toMap(nome, Function.identity(), (a, b) -> a, HashMap::new));
    }

    /**
     * Salva subito la nuova anagrafica, così ha già l'id per la chiave anti-duplicati.
     */
    private <E> E persisti (E entity) {
        movimentoRepository.getEntityManager().persist(entity);
        return entity;
    }
}
