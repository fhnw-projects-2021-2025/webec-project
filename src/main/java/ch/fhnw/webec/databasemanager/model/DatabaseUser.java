package ch.fhnw.webec.databasemanager.model;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import java.util.Objects;

@Entity
public class DatabaseUser extends AbstractEntity {

    private String displayName;
    private String bitwardenAuthUid;
    @ManyToOne
    private Database database;

    public DatabaseUser(String displayName, String bitwardenAuthUid, Database database) {
        this.displayName = displayName;
        this.bitwardenAuthUid = bitwardenAuthUid;
        this.database = database;
    }

    public DatabaseUser() {
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBitwardenAuthUid() {
        return bitwardenAuthUid;
    }

    public void setBitwardenAuthUid(String bitwardenAuthUid) {
        this.bitwardenAuthUid = bitwardenAuthUid;
    }

    public Database getDatabase() {
        return database;
    }

    public void setDatabase(Database database) {
        this.database = database;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DatabaseUser that = (DatabaseUser) o;
        return Objects.equals(getDisplayName(), that.getDisplayName()) &&
            Objects.equals(getBitwardenAuthUid(), that.getBitwardenAuthUid()) &&
            Objects.equals(getDatabase(), that.getDatabase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDisplayName(), getBitwardenAuthUid(), getDatabase());
    }
}
