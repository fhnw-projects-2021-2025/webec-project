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
import java.util.Optional;

@Service
public class DatabaseServerService {

    protected final DatabaseServerRepository repository;

    public DatabaseServerService(DatabaseServerRepository repository) {
        this.repository = repository;
    }

    public void create(DatabaseServerSaveItem saveItem) throws ValidationException {

        DatabaseServerSaveItemValidator.validate(saveItem);

        DatabaseServer databaseServer = new DatabaseServer(
            saveItem.displayName(),
            saveItem.hostname(),
            saveItem.driver(),
            saveItem.port(),
            saveItem.bitwardenAuthUid());
        databaseServer.setCreatedOn(new Date());

        repository.save(databaseServer);
    }

    public void save(Integer id, DatabaseServerSaveItem saveItem) throws ValidationException {

        DatabaseServerSaveItemValidator.validate(saveItem);
        DatabaseServer databaseServer = repository.findById(id).orElseThrow(() -> new InvalidKeyException("DatabaseServer"));
        databaseServer.setHostname(saveItem.hostname());
        databaseServer.setDriver(saveItem.driver());
        databaseServer.setPort(saveItem.port());
        databaseServer.setBitwardenAuthUid(saveItem.bitwardenAuthUid());
        databaseServer.setUpdatedOn(new Date());

        repository.save(databaseServer);
    }

    public Optional<DatabaseServer> getDataByKey(Integer key) {
        return repository.findById(key);
    }

    public List<DatabaseServer> getDataByAll() {
        return repository.findAll();
    }

    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}
