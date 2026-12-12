package carmine.pittella.home.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Corpo JSON di tutte le risposte di errore. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorBody {

    private String exceptionId;
    private String message;
    private String customCause;
    /** solo per gli errori di validazione (400): un elemento per ogni campo non valido */
    private List<Violazione> violazioni;

    public record Violazione(String campo, String messaggio) {
    }
}
