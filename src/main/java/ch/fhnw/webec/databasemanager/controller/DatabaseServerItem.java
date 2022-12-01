package ch.fhnw.webec.databasemanager.controller;

public record DatabaseServerItem(
        String displayName,
        String driver,
        String hostname,
        Integer port,
        int numberOfDatabases) {

    public String getConnectionString() {
        return String.format("%s://%s:%s", driver, hostname, port);
    }

}