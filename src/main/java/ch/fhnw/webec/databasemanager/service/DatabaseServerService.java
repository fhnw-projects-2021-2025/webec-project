package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
import ch.fhnw.webec.databasemanager.validator.DatabaseServerSaveItemValidator;

import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DatabaseServerService {

    protected final DatabaseServerRepository repository;
    protected final DatabaseService databaseService;

    public DatabaseServerService(DatabaseServerRepository repository, DatabaseService databaseService) {
        this.repository = repository;
        this.databaseService = databaseService;
    }

    public DatabaseServer create(DatabaseServerSaveItem saveItem) throws ValidationException {

        DatabaseServerSaveItemValidator.validate(saveItem);

        DatabaseServer databaseServer = new DatabaseServer(
                saveItem.displayName(),
                saveItem.hostname(),
                saveItem.driver(),
                saveItem.port(),
                saveItem.bitwardenAuthUid());
        databaseServer.setCreatedOn(new Date());

        repository.save(databaseServer);

        // TODO scan for databases on server
        // TODO scan for users on server

        return databaseServer;
    }

    public DatabaseServer save(Integer id, DatabaseServerSaveItem saveItem) throws ValidationException {

        DatabaseServerSaveItemValidator.validate(saveItem);
        DatabaseServer databaseServer = repository.findById(id)
                .orElseThrow(() -> new InvalidKeyException("DatabaseServer"));
        databaseServer.setDisplayName(saveItem.displayName());
        databaseServer.setHostname(saveItem.hostname());
        databaseServer.setDriver(saveItem.driver());
        databaseServer.setPort(saveItem.port());
        databaseServer.setBitwardenAuthUid(saveItem.bitwardenAuthUid());
        databaseServer.setUpdatedOn(new Date());

        repository.save(databaseServer);

        // TODO scan for databases on server
        // TODO scan for users on server

        return databaseServer;
    }

    public DatabaseServer getDataByKey(Integer key) {
        return repository.findById(key).orElseThrow(() -> new InvalidKeyException("databaseServer"));
    }

    public List<DatabaseServer> getDataByAll() {
        return repository.findAll();
    }

    public void deleteById(Integer id) {
        databaseService.deleteByServer(repository
                .findById(id)
                .orElseThrow(() -> new InvalidKeyException("databaseServer")));
        repository.deleteById(id);
    }
}
