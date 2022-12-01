package ch.fhnw.webec.databasemanager.model;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import java.util.List;
import java.util.Objects;

@Entity
public class Database extends AbstractEntity {

    private String sqlName;
    @ManyToOne
    private DatabaseServer databaseServer;
    @Enumerated(EnumType.STRING)
    private DatabasePurpose databasePurpose;
    @OneToMany(mappedBy = "database")
    private List<DatabaseUser> databaseUsers;

    public Database(String sqlName, DatabaseServer databaseServer,
                    DatabasePurpose databasePurpose,
                    DatabaseUser... databaseUsers) {
        this.sqlName = sqlName;
        this.databaseServer = databaseServer;
        this.databasePurpose = databasePurpose;
        this.databaseUsers = List.of(databaseUsers);
    }

    public Database() {
    }

    public String getSqlName() {
        return sqlName;
    }

    public void setSqlName(String sqlName) {
        this.sqlName = sqlName;
    }

    public DatabaseServer getDatabaseServer() {
        return databaseServer;
    }

    public void setDatabaseServer(DatabaseServer databaseServer) {
        this.databaseServer = databaseServer;
    }

    public DatabasePurpose getDatabasePurpose() {
        return databasePurpose;
    }

    public void setDatabasePurpose(DatabasePurpose databasePurpose) {
        this.databasePurpose = databasePurpose;
    }

    public List<DatabaseUser> getDatabaseUsers() {
        return databaseUsers;
    }

    public void setDatabaseUsers(List<DatabaseUser> databaseUsers) {
        this.databaseUsers = databaseUsers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Database database = (Database) o;
        return Objects.equals(getSqlName(), database.getSqlName()) &&
            getDatabaseServer().equals(database.getDatabaseServer()) &&
            getDatabasePurpose() == database.getDatabasePurpose();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSqlName(), getDatabaseServer(), getDatabasePurpose());
    }
}
