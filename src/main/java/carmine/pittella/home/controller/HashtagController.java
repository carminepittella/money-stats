package carmine.pittella.home.controller;

import carmine.pittella.home.model.dto.HashtagDto;
import carmine.pittella.home.security.UtenteCorrente;
import carmine.pittella.home.service.HashtagService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Path("/hashtag")
@Authenticated
@RequiredArgsConstructor
@Produces(MediaType.APPLICATION_JSON)
public class HashtagController {

    private final HashtagService hashtagService;
    private final UtenteCorrente utenteCorrente;

    /** Hashtag dell'utente loggato, in ordine alfabetico. */
    @GET
    public List<HashtagDto> findAll () {
        return hashtagService.findAll(utenteCorrente.id());
    }
}
