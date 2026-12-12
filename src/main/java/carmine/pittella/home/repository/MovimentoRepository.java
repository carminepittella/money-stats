package carmine.pittella.home.repository;

import carmine.pittella.home.exception.BadRequestException;
import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.entity.MovimentoEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class MovimentoRepository implements PanacheRepository<MovimentoEntity> {

    /** Entrate e uscite dei movimenti filtrati (le uscite sono negative). */
    public record Totali(BigDecimal entrate, BigDecimal uscite) {
    }

    /** Data e importo di un movimento, quanto serve per le statistiche. */
    public record DataImporto(LocalDate data, BigDecimal importo) {
    }

    /** Campi che identificano un movimento: due movimenti con la stessa chiave sono duplicati. */
    public record ChiaveMovimento(Long idConto, LocalDate data, BigDecimal importo, String titolo, Long idCategoria) {
        public ChiaveMovimento {
            importo = importo.setScale(2, RoundingMode.HALF_UP);
        }
    }

    /** Movimenti dell'utente che rispettano i filtri, dal più recente. */
    public List<MovimentoEntity> cerca (Long idUtente, MovimentiFilterRequestDto filtro) {
        Where where = where(idUtente, filtro);
        String jpql = """
                select m from MovimentoEntity m
                join fetch m.conto
                left join fetch m.categoria
                left join fetch m.hashtag
                where %s
                order by m.data desc, m.titolo desc
                """.formatted(where.jpql());
        return where.applica(getEntityManager().createQuery(jpql, MovimentoEntity.class)).getResultList();
    }

    public Totali totali (Long idUtente, MovimentiFilterRequestDto filtro) {
        Where where = where(idUtente, filtro);
        String jpql = """
                select coalesce(sum(case when m.importo > 0 then m.importo else 0 end), 0),
                       coalesce(sum(case when m.importo < 0 then m.importo else 0 end), 0)
                from MovimentoEntity m
                where %s
                """.formatted(where.jpql());
        Object[] riga = where.applica(getEntityManager().createQuery(jpql, Object[].class)).getSingleResult();
        return new Totali(decimale(riga[0]), decimale(riga[1]));
    }

    /** Saldo attuale: somma di tutti i movimenti dell'utente, senza filtri. */
    public BigDecimal saldoTotale (Long idUtente) {
        BigDecimal saldo = getEntityManager()
                .createQuery("select sum(m.importo) from MovimentoEntity m where m.utente.id = :idUtente", BigDecimal.class)
                .setParameter("idUtente", idUtente)
                .getSingleResult();
        return decimale(saldo); // null se l'utente non ha movimenti: diventa 0.00
    }

    public List<DataImporto> dateEImporti (Long idUtente, MovimentiFilterRequestDto filtro) {
        Where where = where(idUtente, filtro);
        String jpql = "select m.data, m.importo from MovimentoEntity m where %s".formatted(where.jpql());
        return where.applica(getEntityManager().createQuery(jpql, Object[].class)).getResultList().stream()
                .map(r -> new DataImporto((LocalDate) r[0], decimale(r[1])))
                .toList();
    }

    /** Chiavi dei movimenti già salvati nel periodo, per riconoscere i duplicati in fase di import. */
    public List<ChiaveMovimento> chiaviNelPeriodo (Long idUtente, LocalDate dal, LocalDate al) {
        String jpql = """
                select m.conto.id, m.data, m.importo, m.titolo, c.id
                from MovimentoEntity m left join m.categoria c
                where m.utente.id = :idUtente and m.data between :dal and :al
                """;
        return getEntityManager().createQuery(jpql, Object[].class)
                .setParameter("idUtente", idUtente)
                .setParameter("dal", dal)
                .setParameter("al", al)
                .getResultList().stream()
                .map(r -> new ChiaveMovimento((Long) r[0], (LocalDate) r[1], decimale(r[2]), (String) r[3], (Long) r[4]))
                .toList();
    }


    /*========================== PRIVATE ==========================*/

    private record Where(String jpql, Map<String, Object> parametri) {
        <T> TypedQuery<T> applica (TypedQuery<T> query) {
            parametri.forEach(query::setParameter);
            return query;
        }
    }

    /** Condizione comune a tutte le ricerche: sempre l'utente, più i filtri valorizzati. */
    private Where where (Long idUtente, MovimentiFilterRequestDto filtro) {
        Objects.requireNonNull(idUtente, "idUtente");
        StringBuilder jpql = new StringBuilder("m.utente.id = :idUtente");
        Map<String, Object> parametri = new HashMap<>();
        parametri.put("idUtente", idUtente);

        if (filtro != null) {
            if (filtro.getDataInizio() != null && filtro.getDataFine() != null
                && filtro.getDataInizio().isAfter(filtro.getDataFine())) {
                throw new BadRequestException("FILTRO_PERIODO", "dataInizio non può essere successiva a dataFine");
            }
            if (filtro.getDataInizio() != null) {
                jpql.append(" and m.data >= :dataInizio");
                parametri.put("dataInizio", filtro.getDataInizio());
            }
            if (filtro.getDataFine() != null) {
                jpql.append(" and m.data <= :dataFine");
                parametri.put("dataFine", filtro.getDataFine());
            }
            if (filtro.getIdConto() != null) {
                jpql.append(" and m.conto.id = :idConto");
                parametri.put("idConto", filtro.getIdConto());
            }
            if (filtro.getIdCategoria() != null) {
                jpql.append(" and m.categoria.id = :idCategoria");
                parametri.put("idCategoria", filtro.getIdCategoria());
            }
            if (filtro.getIdHashtag() != null) {
                jpql.append(" and m.hashtag.id = :idHashtag");
                parametri.put("idHashtag", filtro.getIdHashtag());
            }
        }
        return new Where(jpql.toString(), parametri);
    }

    private static BigDecimal decimale (Object valore) {
        if (valore == null) return BigDecimal.ZERO.setScale(2);
        BigDecimal bd = valore instanceof BigDecimal b ? b : new BigDecimal(valore.toString());
        return bd.setScale(2, RoundingMode.HALF_UP);
    }
}
