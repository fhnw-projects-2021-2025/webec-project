package ch.fhnw.webec.databasemanager.common;

import ch.fhnw.webec.databasemanager.model.DatabaseServer;

public class FormatUtility {

    public static String formatConnectionString(DatabaseServer databaseServer) {
        return formatConnectionString(databaseServer.getDriver(), databaseServer.getHostname(), databaseServer.getPort());
    }

    public static String formatConnectionString(String driver, String hostname, Integer port) {
        return String.format("%s://%s:%s", driver, hostname, port);
    }
}
