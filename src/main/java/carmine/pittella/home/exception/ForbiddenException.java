package carmine.pittella.home.exception;

import jakarta.ws.rs.core.Response;

public class ForbiddenException extends BaseHttpException {

    public ForbiddenException (String exceptionId, String message) {
        super(exceptionId, message, Response.Status.FORBIDDEN, "");
    }
}
