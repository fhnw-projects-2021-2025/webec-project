package ch.fhnw.webec.databasemanager.controller.api.server;

public record DatabaseServerDisplayItem(
        Integer id,
        String displayName,
        String connectionString,
        int numberOfDatabases) {
}
