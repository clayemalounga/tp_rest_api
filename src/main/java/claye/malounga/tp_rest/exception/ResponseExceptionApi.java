package claye.malounga.tp_rest.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResponseExceptionApi extends RuntimeException{

    private final HttpStatus  status;

    public ResponseExceptionApi(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
