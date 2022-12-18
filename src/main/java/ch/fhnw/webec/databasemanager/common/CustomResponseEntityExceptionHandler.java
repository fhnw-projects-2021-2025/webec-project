package ch.fhnw.webec.databasemanager.common;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class CustomResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({ ValidationException.class })
    public ResponseEntity<Object> handleValidationExceptions(ValidationException ex) {
        return new ResponseEntity<>(ex.getValidations(), new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({ InvalidKeyException.class })
    public ResponseEntity<Object> handleInvalidKeyException(InvalidKeyException ex) {
        return new ResponseEntity<>("Invalid Key for entity " + ex.getEntity(), new HttpHeaders(),
                HttpStatus.NOT_FOUND);
    }
}
