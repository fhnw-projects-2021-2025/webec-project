package ch.fhnw.webec.databasemanager.dto;

public record DatabaseServerSaveItem(
        String displayName,
        String hostname,
        String driver,
        Integer port,
        String bitwardenAuthUid) {
}