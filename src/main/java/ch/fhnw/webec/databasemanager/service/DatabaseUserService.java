package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.common.ValidationMessage;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class DatabaseUserService {

    protected final DatabaseUserRepository repository;
    protected final DatabaseRepository databaseRepository;

    public DatabaseUserService(DatabaseUserRepository repository, DatabaseRepository databaseRepository) {
        this.repository = repository;
        this.databaseRepository = databaseRepository;
    }

    public DatabaseUser create(Integer databaseId, String name) {

        if (name == null || name.isBlank()) {
            var validations = new ArrayList<ValidationMessage>();
            validations.add(new ValidationMessage("name", "Name is required"));
            throw new ValidationException(validations);
        }

        Database database = databaseRepository.findById(databaseId)
                .orElseThrow(() -> new InvalidKeyException("database"));

        // TODO create bitwarden credentials
        String bitwardenAuthUid = "";

        DatabaseUser user = new DatabaseUser(name, bitwardenAuthUid, database);
        user.setCreatedOn(new Date());

        repository.save(user);

        // TODO create user

        return user;
    }

    public void deleteByDatabaseId(Integer databaseId) {
        Database database = databaseRepository.findById(databaseId)
                .orElseThrow(() -> new InvalidKeyException("database"));

        List<DatabaseUser> users = repository
                .findByDatabase(database)
                .orElseThrow(() -> new InvalidKeyException("database"));
        repository.deleteAll(users);

    }

    public List<DatabaseUser> getDataByDatabaseId(Integer databaseId) {
        Database database = databaseRepository.findById(databaseId)
                .orElseThrow(() -> new InvalidKeyException("database"));
        return repository.findByDatabase(database).orElseThrow();
    }
}
