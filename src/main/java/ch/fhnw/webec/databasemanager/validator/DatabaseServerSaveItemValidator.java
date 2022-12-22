package ch.fhnw.webec.databasemanager.validator;

import java.util.ArrayList;

import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.common.ValidationMessage;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;

public class DatabaseServerSaveItemValidator {

    public static void validate(DatabaseServerSaveItem saveItem) {
        var validations = new ArrayList<ValidationMessage>();

        if (saveItem.displayName() == null || saveItem.displayName().isBlank()) {
            validations.add(new ValidationMessage("displayName", "Display name is required"));
        }

        if (saveItem.driver() == null || saveItem.driver().isBlank()) {
            validations.add(new ValidationMessage("driver", "Display name is required"));
        }

        if (saveItem.hostname() == null || saveItem.hostname().isBlank()) {
            validations.add(new ValidationMessage("hostname", "Hostname is required"));
        }

        if (saveItem.port() == null) {
            validations.add(new ValidationMessage("port", "Port name is required"));
        }
        if (saveItem.port() < 0) {
            validations.add(new ValidationMessage("port", "Port must be greater than 0"));
        }
        if (saveItem.port() >= 65535) {
            validations.add(new ValidationMessage("port", "Port must be less than 65535"));
        }

        if (saveItem.bitwardenAuthUid() == null || saveItem.bitwardenAuthUid().isBlank()) {
            validations.add(new ValidationMessage("bitwardenAuthUid", "Bitwarden-Auth-Uid name is required"));
        }

        if (!validations.isEmpty()) {
            throw new ValidationException(validations);
        }
    }

}