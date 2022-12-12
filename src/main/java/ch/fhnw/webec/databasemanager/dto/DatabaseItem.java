package ch.fhnw.webec.databasemanager.dto;

import ch.fhnw.webec.databasemanager.model.DatabasePurpose;

public record DatabaseItem(
    Integer id,
    String sqlName,
    Integer databaseServerId,
    DatabasePurpose purpose
) {
}
