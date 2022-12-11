package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DatabaseServerRepository extends IRepository<DatabaseServer> {

    @Query("SELECT s FROM DatabaseServer s WHERE s.displayName = ?1")
    Optional<DatabaseServer> findByDisplayName(String displayName);
}
