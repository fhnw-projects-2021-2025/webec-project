package ch.fhnw.webec.databasemanager.common;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({ ValidationException.class })
    public ResponseEntity<Object> handleValidationExceptions(ValidationException ex) {
        return new ResponseEntity<Object>(ex.getValidations(), new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }
}
