package ch.fhnw.webec.databasemanager.dto;

public record DatabaseServerItem(
        Integer id,
        String displayName,
        String hostname,
        String driver,
        Integer port,
        String bitwardenAuthUid) {
}
