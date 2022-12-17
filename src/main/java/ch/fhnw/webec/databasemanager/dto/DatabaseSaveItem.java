package ch.fhnw.webec.databasemanager.dto;

import ch.fhnw.webec.databasemanager.model.DatabasePurpose;

public record DatabaseSaveItem(
    String sqlName,
    Integer databaseServerId,
    DatabasePurpose purpose
) {

}
