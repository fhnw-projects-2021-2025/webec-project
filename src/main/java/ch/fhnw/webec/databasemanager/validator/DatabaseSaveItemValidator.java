package ch.fhnw.webec.databasemanager.validator;

import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.common.ValidationMessage;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;

import java.util.ArrayList;

public class DatabaseSaveItemValidator {

    public static void validate(DatabaseSaveItem saveItem) {
        var validations = new ArrayList<ValidationMessage>();

        if (saveItem.sqlName() == null || saveItem.sqlName().isBlank()) {
            validations.add(new ValidationMessage("sqlName", "Sql name is required"));
        }

        if (saveItem.databaseServerId() == null) {
            validations.add(new ValidationMessage("databaseServer", "Database Server is required"));
        }

        if (saveItem.purpose() == null) {
            validations.add(new ValidationMessage("purpose", "Purpose name is required"));
        }

        // TODO validate bitwarden auth uid

        if (!validations.isEmpty()) {
            throw new ValidationException(validations);
        }
    }
}
