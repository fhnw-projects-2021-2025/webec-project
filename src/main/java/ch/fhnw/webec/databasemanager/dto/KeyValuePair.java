package ch.fhnw.webec.databasemanager.dto;

public record KeyValuePair<K, V>(
    K id,
    V displayText
) {
}
