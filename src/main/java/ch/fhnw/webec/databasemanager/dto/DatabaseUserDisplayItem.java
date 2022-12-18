package ch.fhnw.webec.databasemanager.dto;

public record DatabaseUserDisplayItem(
    String displayName,
    String createdOn,
    String updatedOn
) {
}
