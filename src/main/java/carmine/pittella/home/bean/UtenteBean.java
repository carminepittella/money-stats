package carmine.pittella.home.bean;

import carmine.pittella.home.exception.ConflictDatabaseException;
import carmine.pittella.home.exception.EntityNotFoundException;
import carmine.pittella.home.mapper.UtenteMapper;
import carmine.pittella.home.model.dto.UtenteDto;
import carmine.pittella.home.model.entity.UtenteEntity;
import carmine.pittella.home.repository.UtenteRepository;
import carmine.pittella.home.service.UtenteService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
@ApplicationScoped
@RequiredArgsConstructor
public class UtenteBean implements UtenteService {

    private final UtenteMapper utenteMapper;
    private final UtenteRepository utenteRepository;

    @Override
    @Transactional
    public UtenteDto createUtente (UtenteDto newUtente) {
        if (utenteRepository.existsByUsername(newUtente.getUsername())) {
            throw new ConflictDatabaseException("UTENTE_DUPLICATO",
                    String.format("username: %s esiste già, scegli un altro username", newUtente.getUsername()));
        }
        UtenteEntity entity = utenteMapper.toEntity(newUtente);
        utenteRepository.persist(entity);
        log.info("Utente creato: {}", entity.getUsername());
        return utenteMapper.toDto(entity);
    }

    @Override
    public Optional<UtenteDto> findByUsername (String username) {
        return utenteRepository.findByUsername(username).map(utenteMapper::toDto);
    }

    @Override
    public UtenteDto findById (Long id) {
        return utenteRepository.findByIdOptional(id)
                .map(utenteMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException("UTENTE", "Utente non trovato"));
    }

    @Override
    public List<UtenteDto> findAll () {
        return utenteMapper.toDtoList(utenteRepository.findAllSorted());
    }
}
