package ch.fhnw.webec.databasemanager.common;

public class InvalidKeyException extends RuntimeException {

    private final String entity;

    public InvalidKeyException(String entity) {
        this.entity = entity;
    }

    public String getEntity() {
        return entity;
    }
}
