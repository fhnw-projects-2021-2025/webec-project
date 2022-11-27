package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import org.springframework.stereotype.Service;

@Service
public class DatabaseService extends AbstractDatabaseService<Database, DatabaseRepository> {

    public DatabaseService(DatabaseRepository repository) {
        super(repository);
    }
}
