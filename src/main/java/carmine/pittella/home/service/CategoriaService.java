package carmine.pittella.home.service;

import carmine.pittella.home.model.dto.CategoriaDto;

import java.util.List;

public interface CategoriaService {

    /** Categoria dell'utente, in ordine alfabetico. */
    List<CategoriaDto> findAll (Long idUtente);
}
