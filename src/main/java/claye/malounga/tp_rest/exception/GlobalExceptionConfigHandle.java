package claye.malounga.tp_rest.exception;

import claye.malounga.tp_rest.exception.dto.ResponseException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;

@RestControllerAdvice
public class GlobalExceptionConfigHandle {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ResponseException> handleBadCredentials(
            BadCredentialsException ex) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ResponseException(
                        "Email ou mot de passe incorrect",
                        HttpStatus.UNAUTHORIZED.value(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(ResponseExceptionApi.class)
    public ResponseEntity<ResponseException> handleException(ResponseExceptionApi ex) {
        return ResponseEntity
                .status(ex.getStatus())
                .body( new ResponseException(
                        ex.getMessage(),
                        ex.getStatus().value(),
                        LocalDateTime.now()
                ));
    }

    //
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ResponseException> handleException(NoResourceFoundException ex) {
        return ResponseEntity
                .status(ex.getStatusCode())
                .body( new ResponseException(
                        "L'URL demandée ne correspond à aucune ressource disponible.",
                        HttpStatus.NOT_FOUND.value(),
                        LocalDateTime.now()
                ));
    }

    // Pour les erreurs des coffee qui ne respectent pas les champs sont vide coter dto.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseException> handleException(MethodArgumentNotValidException ex) {
        ArrayList<String> errors = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.add(fieldError.getField() + ": " + fieldError.getDefaultMessage() + " \\r ");
        }
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body( new ResponseException(
                        String.valueOf(errors),
                        HttpStatus.BAD_REQUEST.value(),
                        LocalDateTime.now()
                ));
    }

    // Pour la bidding depuis le controller de l'object en dto
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseException> handleException(HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body( new ResponseException(
                        "Requete invalide. JSON invalide ou types incorrets",
                        HttpStatus.BAD_REQUEST.value(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseException> handleException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        new ResponseException(
                                ex.getMessage(),
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                LocalDateTime.now()
                        )
                );
    }


}
