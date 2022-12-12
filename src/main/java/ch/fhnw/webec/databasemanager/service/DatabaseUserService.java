package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class DatabaseUserService {

    protected final DatabaseUserRepository repository;

    public DatabaseUserService(DatabaseUserRepository repository) {
        this.repository = repository;
    }

    public void create(Database database, String name) {

        // TODO create bitwarden credentials
        String bitwardenAuthUid = "";

        DatabaseUser user = new DatabaseUser(
            name,
            bitwardenAuthUid,
            database);
        user.setCreatedOn(new Date());

        repository.save(user);

        // TODO create user
    }

    public void deleteByDatabase(Database database) {
        List<DatabaseUser> users = repository
            .findByDatabase(database)
            .orElseThrow(() -> new InvalidKeyException("database"));
        repository.deleteAll(users);

    }
}
