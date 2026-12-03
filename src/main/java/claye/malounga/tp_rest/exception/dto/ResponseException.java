package claye.malounga.tp_rest.exception.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResponseException implements Serializable {

    private String message;
    private int statusCode;
    LocalDateTime dateTime;

}
