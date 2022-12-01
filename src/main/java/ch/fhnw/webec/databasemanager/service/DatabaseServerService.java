package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
import org.springframework.stereotype.Service;

@Service
public class DatabaseServerService extends AbstractDatabaseService<DatabaseServer, DatabaseServerRepository> {

    public DatabaseServerService(DatabaseServerRepository repository) {
        super(repository);
    }
}
