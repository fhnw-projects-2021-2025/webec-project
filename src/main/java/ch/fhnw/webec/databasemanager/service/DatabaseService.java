package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
import ch.fhnw.webec.databasemanager.validator.DatabaseSaveItemValidator;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class DatabaseService {

    protected final DatabaseRepository repository;
    protected final DatabaseServerRepository databaseServerRepository;

    public DatabaseService(DatabaseRepository repository, DatabaseServerRepository databaseServerRepository) {
        this.repository = repository;
        this.databaseServerRepository = databaseServerRepository;
    }

    public List<Database> getDataByAll() {
        return repository.findAll();
    }

    public void create(DatabaseSaveItem saveItem) {

        DatabaseSaveItemValidator.validate(saveItem);
        DatabaseServer databaseServer = databaseServerRepository.findByDisplayName(saveItem.databaseServer()).orElseThrow(() -> new InvalidKeyException("DatabaseServer"));

        Database database = new Database(
            saveItem.sqlName(),
            databaseServer,
            saveItem.purpose()
        );
        database.setCreatedOn(new Date());

        repository.save(database);

        // TODO create database

    }

    public void save(Integer id, DatabaseSaveItem saveItem) {

        DatabaseSaveItemValidator.validate(saveItem);
        Database database = repository.findById(id).orElseThrow(() -> new InvalidKeyException("Database"));
        DatabaseServer databaseServer = databaseServerRepository.findByDisplayName(saveItem.databaseServer()).orElseThrow(() -> new InvalidKeyException("DatabaseServer"));
        database.setDatabasePurpose(saveItem.purpose());
        database.setSqlName(saveItem.sqlName());
        database.setDatabaseServer(databaseServer);
        database.setUpdatedOn(new Date());

        repository.save(database);
    }

    public void deleteById(Integer id) {
        repository.deleteById(id);
    }

    public Optional<Database> getDataByKey(Integer id) {
        return repository.findById(id);
    }
}
