package carmine.pittella.home.service;

import carmine.pittella.home.model.dto.HashtagDto;

import java.util.List;

public interface HashtagService {

    /** Hashtag dell'utente, in ordine alfabetico. */
    List<HashtagDto> findAll (Long idUtente);
}
