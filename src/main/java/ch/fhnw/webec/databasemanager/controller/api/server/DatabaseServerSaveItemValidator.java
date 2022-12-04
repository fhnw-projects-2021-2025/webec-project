package ch.fhnw.webec.databasemanager.controller.api.server;

import java.util.HashMap;

import ch.fhnw.webec.databasemanager.core.ValidationException;

public class DatabaseServerSaveItemValidator {

    public static void validate(DatabaseServerSaveItem saveItem) {
        var validations = new HashMap<String, String>();

        if (saveItem.displayName().isBlank()) {
            validations.put("displayName", "Display name is required");
        }

        if (saveItem.driver().isBlank()) {
            validations.put("driver", "1 Display name is required");
        }

        // todo: add validators

        if (!validations.isEmpty()) {
            throw new ValidationException(validations);
        }
    }

}