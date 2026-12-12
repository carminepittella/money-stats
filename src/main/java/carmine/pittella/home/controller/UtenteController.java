package carmine.pittella.home.controller;

import carmine.pittella.home.model.dto.UtenteDto;
import carmine.pittella.home.security.UtenteCorrente;
import carmine.pittella.home.service.UtenteService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Path("/utenti")
@RequiredArgsConstructor
@Produces(MediaType.APPLICATION_JSON)
public class UtenteController {

    private final UtenteService utenteService;
    private final UtenteCorrente utenteCorrente;

    /** Tutti gli utenti: solo per gli amministratori. */
    @GET
    @RolesAllowed("ADMIN")
    public List<UtenteDto> findAll () {
        return utenteService.findAll();
    }

    /** Dati dell'utente loggato. */
    @GET
    @Path("/me")
    @Authenticated
    public UtenteDto me () {
        return utenteService.findById(utenteCorrente.id());
    }
}
