package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserService {

    protected final DatabaseUserRepository repository;

    public DatabaseUserService(DatabaseUserRepository repository) {
        this.repository = repository;
    }
}
