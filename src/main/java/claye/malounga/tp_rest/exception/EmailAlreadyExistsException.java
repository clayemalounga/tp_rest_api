package claye.malounga.tp_rest.exception;

import claye.malounga.tp_rest.exception.dto.ResponseException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public class EmailAlreadyExistsException extends ResponseExceptionApi {

    public EmailAlreadyExistsException(String message) {
        super(HttpStatus.CONFLICT, message);
    }


}
