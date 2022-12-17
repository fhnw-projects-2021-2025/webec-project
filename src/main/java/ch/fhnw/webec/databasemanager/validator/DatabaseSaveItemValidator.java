package ch.fhnw.webec.databasemanager.validator;

import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;

import java.util.HashMap;

public class DatabaseSaveItemValidator {

    public static void validate(DatabaseSaveItem saveItem) {
        var validations = new HashMap<String, String>();

        if (saveItem.sqlName() == null || saveItem.sqlName().isBlank()) {
            validations.put("sqlName", "Sql name is required");
        }

        if (saveItem.databaseServerId() == null) {
            validations.put("databaseServer", "Database Server is required");
        }

        if (saveItem.purpose() == null) {
            validations.put("purpose", "Purpose name is required");
        }

        // todo: add validators

        if (!validations.isEmpty()) {
            throw new ValidationException(validations);
        }
    }
}
