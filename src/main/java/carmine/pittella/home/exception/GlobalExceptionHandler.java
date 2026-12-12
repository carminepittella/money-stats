package carmine.pittella.home.exception;

import io.quarkus.hibernate.validator.runtime.jaxrs.ResteasyReactiveViolationException;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Comparator;
import java.util.List;

/**
 * Converte ogni eccezione in una risposta JSON con {@link ErrorBody}, così il frontend gestisce un solo formato.
 */
@Slf4j
public class GlobalExceptionHandler {

    /** Errori applicativi: status e messaggio decisi da chi lancia l'eccezione. */
    @ServerExceptionMapper
    public Response applicativa (BaseHttpException e) {
        log.warn("{} - {}", e.getExceptionId(), e.getMessage());
        return risposta(e.getHttpStatus().getStatusCode(), ErrorBody.builder()
                .exceptionId(e.getExceptionId())
                .message(e.getMessage())
                .customCause(e.getCustomCause())
                .build());
    }

    /**
     * Bean Validation sui parametri degli endpoint (@Valid): 400 con l'elenco dei campi non validi.
     * ResteasyReactiveViolationException va indicata esplicitamente, altrimenti vince il mapper di Quarkus.
     */
    @ServerExceptionMapper({ConstraintViolationException.class, ResteasyReactiveViolationException.class})
    public Response validazione (ConstraintViolationException e) {
        List<ErrorBody.Violazione> violazioni = e.getConstraintViolations().stream()
                .map(v -> new ErrorBody.Violazione(campo(v), v.getMessage()))
                .sorted(Comparator.comparing(ErrorBody.Violazione::campo))
                .toList();
        return risposta(400, ErrorBody.builder()
                .exceptionId("VALIDAZIONE_BAD_REQUEST")
                .message("Dati della richiesta non validi")
                .violazioni(violazioni)
                .build());
    }

    /** Errori HTTP standard (404 percorso inesistente, 405 metodo errato, 400 JSON malformato, ...). */
    @ServerExceptionMapper
    public Response http (WebApplicationException e) {
        int status = e.getResponse().getStatus();
        return risposta(status, ErrorBody.builder()
                .exceptionId("HTTP_" + status)
                .message(e.getMessage())
                .build());
    }

    /** Token mancante, scaduto o non valido. */
    @ServerExceptionMapper({AuthenticationFailedException.class, UnauthorizedException.class})
    public Response nonAutenticato () {
        return risposta(401, ErrorBody.builder()
                .exceptionId("NON_AUTENTICATO")
                .message("Effettua il login")
                .build());
    }

    /** Utente autenticato ma senza il ruolo richiesto. */
    @ServerExceptionMapper(ForbiddenException.class)
    public Response nonAutorizzato () {
        return risposta(403, ErrorBody.builder()
                .exceptionId("NON_AUTORIZZATO")
                .message("Non hai i permessi per questa operazione")
                .build());
    }

    /** Qualsiasi altro errore: dettagli solo nel log, al client un messaggio generico. */
    @ServerExceptionMapper
    public Response imprevista (Exception e) {
        log.error("Errore non gestito", e);
        return risposta(500, ErrorBody.builder()
                .exceptionId("ERRORE_INTERNO")
                .message("Si è verificato un errore imprevisto")
                .build());
    }


    /*========================== PRIVATE ==========================*/

    private static Response risposta (int status, ErrorBody body) {
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }

    /** Ultimo nodo del percorso: "register.request.password" diventa "password". */
    private static String campo (ConstraintViolation<?> violazione) {
        String campo = null;
        for (Path.Node nodo : violazione.getPropertyPath()) {
            campo = nodo.getName();
        }
        return campo;
    }
}
