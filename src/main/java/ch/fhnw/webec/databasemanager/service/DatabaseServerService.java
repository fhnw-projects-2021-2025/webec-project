package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.controller.api.server.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.controller.api.server.DatabaseServerSaveItemValidator;
import ch.fhnw.webec.databasemanager.core.ValidationException;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;

import org.springframework.stereotype.Service;

@Service
public class DatabaseServerService extends AbstractDatabaseService<DatabaseServer, DatabaseServerRepository> {

    public DatabaseServerService(DatabaseServerRepository repository) {
        super(repository);
    }

    public void create(DatabaseServerSaveItem saveItem) throws ValidationException {

        DatabaseServerSaveItemValidator.validate(saveItem);

        repository.save(new DatabaseServer(
                saveItem.displayName(),
                saveItem.hostname(),
                saveItem.driver(),
                saveItem.port(),
                saveItem.bitwardenAuthUid()));
    }

    public void save(Integer id, DatabaseServerSaveItem saveItem) throws ValidationException {

        DatabaseServerSaveItemValidator.validate(saveItem);

        repository.save(new DatabaseServer(
                id,
                saveItem.displayName(),
                saveItem.hostname(),
                saveItem.driver(),
                saveItem.port(),
                saveItem.bitwardenAuthUid()));
    }
}
