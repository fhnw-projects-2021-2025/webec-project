package ch.fhnw.webec.databasemanager.dto;

import ch.fhnw.webec.databasemanager.model.DatabasePurpose;

public record DatabaseItem(
    Integer id,
    String sqlName,
    String databaseServer,
    DatabasePurpose purpose
) {
}
