package ch.fhnw.webec.databasemanager.dto;

import ch.fhnw.webec.databasemanager.model.DatabasePurpose;

public record DatabaseDisplayItem(
        Integer id,
        String sqlName,
        String server,
        DatabasePurpose purpose,
        String createdOn,
        String updatedOn) {
}