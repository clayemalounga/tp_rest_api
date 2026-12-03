package claye.malounga.tp_rest.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends ResponseExceptionApi{

    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
