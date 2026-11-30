package carmine.pittella.home.security;

import carmine.pittella.home.exception.UnauthorizedException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

/**
 * Utente autenticato della richiesta corrente, letto dal token JWT.
 * Il claim "sub" contiene l'id dell'utente (impostato in fase di login).
 */
@RequestScoped
public class UtenteCorrente {

    @Inject
    JsonWebToken jwt;

    public Long id () {
        String subject = jwt.getSubject();
        if (subject == null) {
            throw new UnauthorizedException("TOKEN_NON_VALIDO", "Token senza identificativo utente: effettua di nuovo il login");
        }
        return Long.valueOf(subject);
    }
}
