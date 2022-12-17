package ch.fhnw.webec.databasemanager.validator;

import java.util.HashMap;

import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;

public class DatabaseServerSaveItemValidator {

    public static void validate(DatabaseServerSaveItem saveItem) {
        var validations = new HashMap<String, String>();

        if (saveItem.displayName() == null || saveItem.displayName().isBlank()) {
            validations.put("displayName", "Display name is required");
        }

        if (saveItem.driver() == null || saveItem.driver().isBlank()) {
            validations.put("driver", "Display name is required");
        }

        if(saveItem.hostname() == null || saveItem.hostname().isBlank()) {
            validations.put("hostname", "Hostname is required");
        }

        if(saveItem.port() == null) {
            validations.put("port", "Port name is required");
        }

        if(saveItem.bitwardenAuthUid() == null || saveItem.bitwardenAuthUid().isBlank()) {
            validations.put("bitwardenAuthUid", "Bitwarden-Auth-Uid name is required");
        }

        if (!validations.isEmpty()) {
            throw new ValidationException(validations);
        }
    }

}