package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface DatabaseUserRepository extends IRepository<DatabaseUser> {

    @Query("SELECT u FROM DatabaseUser u WHERE u.database = ?1")
    Optional<List<DatabaseUser>> findByDatabase(Database database);
}
