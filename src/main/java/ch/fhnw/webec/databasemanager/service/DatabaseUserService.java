package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserService extends AbstractDatabaseService<DatabaseUser, DatabaseUserRepository> {

    public DatabaseUserService(DatabaseUserRepository repository) {
        super(repository);
    }
}
