package carmine.pittella.home.service;

import carmine.pittella.home.model.dto.ContoDto;

import java.util.List;

public interface ContoService {

    /** Conto dell'utente, in ordine alfabetico. */
    List<ContoDto> findAll (Long idUtente);
}
