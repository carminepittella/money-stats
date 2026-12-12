package carmine.pittella.home.service;

import carmine.pittella.home.model.dto.UtenteDto;

import java.util.List;
import java.util.Optional;

public interface UtenteService {

    /** Crea l'utente; la password deve essere già cifrata. */
    UtenteDto createUtente (UtenteDto newUtente);

    Optional<UtenteDto> findByUsername (String username);

    UtenteDto findById (Long id);

    List<UtenteDto> findAll ();
}
