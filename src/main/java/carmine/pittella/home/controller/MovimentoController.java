package carmine.pittella.home.controller;

import carmine.pittella.home.model.dto.MovimentoDto;
import carmine.pittella.home.model.dto.request.MovimentiFilterRequestDto;
import carmine.pittella.home.model.dto.response.ImportResultDto;
import carmine.pittella.home.security.UtenteCorrente;
import carmine.pittella.home.service.MovimentoService;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;

@Path("/movimenti")
@Authenticated
@RequiredArgsConstructor
@Produces(MediaType.APPLICATION_JSON)
public class MovimentoController {

    private final MovimentoService movimentoService;
    private final UtenteCorrente utenteCorrente;

    /** Movimenti dell'utente loggato; i query param sono filtri opzionali. */
    @GET
    public List<MovimentoDto> cerca (@BeanParam MovimentiFilterRequestDto filtro) {
        return movimentoService.cerca(utenteCorrente.id(), filtro);
    }

    /** Import da file Excel (.xlsx), campo multipart "file". */
    @POST
    @Path("/import")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public ImportResultDto importa (@RestForm("file") FileUpload file) {
        return movimentoService.importaExcel(utenteCorrente.id(), file);
    }
}
