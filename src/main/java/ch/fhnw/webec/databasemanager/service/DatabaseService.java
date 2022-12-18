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

@Service
public class DatabaseService {

    protected final DatabaseRepository repository;
    protected final DatabaseServerRepository databaseServerRepository;
    protected final DatabaseUserService databaseUserService;

    public DatabaseService(DatabaseRepository repository, DatabaseServerRepository databaseServerRepository, DatabaseUserService databaseUserService) {
        this.repository = repository;
        this.databaseServerRepository = databaseServerRepository;
        this.databaseUserService = databaseUserService;
    }

    public List<Database> getDataByAll() {
        return repository.findAll();
    }

    public Database create(DatabaseSaveItem saveItem) {

        DatabaseSaveItemValidator.validate(saveItem);
        DatabaseServer databaseServer = databaseServerRepository.findById(saveItem.databaseServerId()).orElseThrow(() -> new InvalidKeyException("DatabaseServer"));

        Database database = new Database(
            saveItem.sqlName(),
            databaseServer,
            saveItem.purpose()
        );
        database.setCreatedOn(new Date());
        database = repository.save(database);

        database.setDatabaseUsers(List.of(databaseUserService.create(database.getId(), database.getSqlName())));

        // TODO create database

        return database;
    }

    public Database save(Integer id, DatabaseSaveItem saveItem) {

        DatabaseSaveItemValidator.validate(saveItem);
        Database database = repository.findById(id).orElseThrow(() -> new InvalidKeyException("Database"));
        DatabaseServer databaseServer = databaseServerRepository.findById(saveItem.databaseServerId()).orElseThrow(() -> new InvalidKeyException("DatabaseServer"));
        database.setDatabasePurpose(saveItem.purpose());
        database.setSqlName(saveItem.sqlName());
        database.setDatabaseServer(databaseServer);
        database.setUpdatedOn(new Date());

        repository.save(database);

        return database;
    }

    public void deleteById(Integer id) {
        Database database = repository.findById(id).orElseThrow(() -> new InvalidKeyException("Database"));
        databaseUserService.deleteByDatabaseId(database.getId());
        repository.deleteById(database.getId());
    }

    public Database getDataByKey(Integer id) {
        return repository.findById(id).orElseThrow(() -> new InvalidKeyException("database"));
    }

    public void deleteByServer(DatabaseServer databaseServer) {
        databaseServer = databaseServerRepository.findById(databaseServer.getId()).orElseThrow(() -> new InvalidKeyException("databaseServer"));

        List<Database> databases = repository
            .findByDatabaseServer(databaseServer)
            .orElseThrow(() -> new InvalidKeyException("databaseServer"));

        for(Database database : databases) {
            databaseUserService.deleteByDatabaseId(database.getId());
            repository.deleteById(database.getId());
        }
    }
}
