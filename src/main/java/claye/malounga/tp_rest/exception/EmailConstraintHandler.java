package claye.malounga.tp_rest.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.Locale;

@Component
public class EmailConstraintHandler {

    public boolean isEmailConstraintViolation(Throwable exception) {

        Throwable current = exception;

        while (current != null) {

            if (current instanceof ConstraintViolationException violation) {

                if ("uk_users_email".equalsIgnoreCase(
                        violation.getConstraintName())) {
                    return true;
                }
            }

            if (current instanceof SQLException sqlException) {

                boolean uniqueViolation =
                        "23505".equals(sqlException.getSQLState());

                boolean emailConstraint =
                        sqlException.getMessage() != null &&
                                sqlException.getMessage()
                                        .toLowerCase(Locale.ROOT)
                                        .contains("uk_users_email");

                if (uniqueViolation && emailConstraint) {
                    return true;
                }
            }

            current = current.getCause();
        }

        return false;
    }
}