package ch.fhnw.webec.databasemanager.controller.api.server;

public record DatabaseServerItem(
        Integer id,
        String displayName,
        String hostname,
        String driver,
        Integer port,
        String bitwardenAuthUid) {
}
