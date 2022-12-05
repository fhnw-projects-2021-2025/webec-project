package ch.fhnw.webec.databasemanager.validator;

import java.util.HashMap;

import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;

public class DatabaseServerSaveItemValidator {

    public static void validate(DatabaseServerSaveItem saveItem) {
        var validations = new HashMap<String, String>();

        if (saveItem.displayName().isBlank()) {
            validations.put("displayName", "Display name is required");
        }

        if (saveItem.driver().isBlank()) {
            validations.put("driver", "Display name is required");
        }

        // todo: add validators

        if (!validations.isEmpty()) {
            throw new ValidationException(validations);
        }
    }

}