package ch.fhnw.webec.databasemanager.core;

import java.util.HashMap;

public class ValidationException extends RuntimeException {

    private final HashMap<String, String> validations;

    public ValidationException(HashMap<String, String> validations) {
        this.validations = validations;
    }

    public HashMap<String, String> getValidations() {
        return validations;
    }
}
