package ch.fhnw.webec.databasemanager.controller.api.server;

public record DatabaseServerSaveItem(
        String displayName,
        String hostname,
        String driver,
        Integer port,
        String bitwardenAuthUid) {
}