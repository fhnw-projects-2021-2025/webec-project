package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DatabaseRepository extends IRepository<Database> {

    @Query("SELECT s FROM Database s WHERE s.databaseServer = ?1")
    Optional<List<Database>> findByDatabaseServer(DatabaseServer databaseServer);
}
