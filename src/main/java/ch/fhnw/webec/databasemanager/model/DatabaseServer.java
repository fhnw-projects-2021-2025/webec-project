package ch.fhnw.webec.databasemanager.model;

import javax.persistence.Entity;
import javax.persistence.OneToMany;
import java.util.List;
import java.util.Objects;

@Entity
public class DatabaseServer extends AbstractEntity {

    private String displayName;
    private String hostname;
    private String driver;
    private Integer port;
    private String bitwardenAuthUid;
    @OneToMany(mappedBy = "databaseServer")
    private List<Database> databases;

    public DatabaseServer(String displayName, String hostname, String driver, Integer port,
            String bitwardenAuthUid, Database... databases) {
        this.displayName = displayName;
        this.hostname = hostname;
        this.driver = driver;
        this.port = port;
        this.bitwardenAuthUid = bitwardenAuthUid;
        this.databases = List.of(databases);
    }

    public DatabaseServer(Integer id, String displayName, String hostname, String driver, Integer port,
            String bitwardenAuthUid, Database... databases) {
        setId(id);
        this.displayName = displayName;
        this.hostname = hostname;
        this.driver = driver;
        this.port = port;
        this.bitwardenAuthUid = bitwardenAuthUid;
        this.databases = List.of(databases);
    }

    public DatabaseServer() {
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getDriver() {
        return driver;
    }

    public void setDriver(String driver) {
        this.driver = driver;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getBitwardenAuthUid() {
        return bitwardenAuthUid;
    }

    public void setBitwardenAuthUid(String bitwardenAuthUid) {
        this.bitwardenAuthUid = bitwardenAuthUid;
    }

    public List<Database> getDatabases() {
        return databases;
    }

    public void setDatabases(List<Database> databaseServers) {
        this.databases = databaseServers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DatabaseServer that = (DatabaseServer) o;
        return Objects.equals(getDisplayName(), that.getDisplayName()) &&
                Objects.equals(getHostname(), that.getHostname()) &&
                Objects.equals(getDriver(), that.getDriver()) &&
                Objects.equals(getPort(), that.getPort()) &&
                Objects.equals(getBitwardenAuthUid(), that.getBitwardenAuthUid());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDisplayName(), getHostname(), getDriver(), getPort(), getBitwardenAuthUid());
    }
}
