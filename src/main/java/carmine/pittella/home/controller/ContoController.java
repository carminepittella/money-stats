package carmine.pittella.home.controller;

import carmine.pittella.home.model.dto.ContoDto;
import carmine.pittella.home.security.UtenteCorrente;
import carmine.pittella.home.service.ContoService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Path("/conti")
@Authenticated
@RequiredArgsConstructor
@Produces(MediaType.APPLICATION_JSON)
public class ContoController {

    private final ContoService contoService;
    private final UtenteCorrente utenteCorrente;

    /** Conti dell'utente loggato, in ordine alfabetico. */
    @GET
    public List<ContoDto> findAll () {
        return contoService.findAll(utenteCorrente.id());
    }
}
