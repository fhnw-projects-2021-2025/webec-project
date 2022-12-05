package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DatabaseService {

    protected final DatabaseRepository repository;

    public DatabaseService(DatabaseRepository repository) {
        this.repository = repository;
    }

    public List<Database> getDataByAll() {
        return repository.findAll();
    }
}
