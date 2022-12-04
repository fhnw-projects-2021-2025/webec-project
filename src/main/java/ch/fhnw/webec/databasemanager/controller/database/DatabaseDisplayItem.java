package ch.fhnw.webec.databasemanager.controller.database;

import ch.fhnw.webec.databasemanager.model.DatabasePurpose;

public record DatabaseDisplayItem(
        Integer id,
        String sqlName,
        String server,
        DatabasePurpose purpose) {
}