package ch.fhnw.webec.databasemanager.common;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ValidationException extends RuntimeException {

    private final List<ValidationMessage> validations;

    public ValidationException(List<ValidationMessage> validations) {
        this.validations = validations;
    }

    public Map<String, Set<String>> getValidations() {
        return validations.stream()
                .collect(Collectors.groupingBy(ValidationMessage::field, Collectors.mapping(ValidationMessage::message, Collectors.toSet())));
    }

}
