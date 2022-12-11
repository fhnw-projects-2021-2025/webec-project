package ch.fhnw.webec.databasemanager.dto;

public record DatabaseServerDisplayItem(
    Integer id,
    String displayName,
    String connectionString,
    int numberOfDatabases,
    String createdOn,
    String updatedOn) {
}
