package ch.fhnw.webec.databasemanager.controller;

public record DatabaseItem(
        String sqlName,
        String server,
        String purpose) {
}