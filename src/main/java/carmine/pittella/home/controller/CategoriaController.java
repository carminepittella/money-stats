package carmine.pittella.home.controller;

import carmine.pittella.home.model.dto.CategoriaDto;
import carmine.pittella.home.security.UtenteCorrente;
import carmine.pittella.home.service.CategoriaService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Path("/categorie")
@Authenticated
@RequiredArgsConstructor
@Produces(MediaType.APPLICATION_JSON)
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final UtenteCorrente utenteCorrente;

    /**
     * Categorie dell'utente loggato, in ordine alfabetico.
     */
    @GET
    public List<CategoriaDto> findAll () {
        return categoriaService.findAll(utenteCorrente.id());
    }
}
