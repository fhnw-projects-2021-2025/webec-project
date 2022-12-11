package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
import ch.fhnw.webec.databasemanager.service.DatabaseService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

import java.util.ArrayList;
import java.util.List;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
public class DatabaseUserRepositoryTest extends AbstractRepositoryTest<DatabaseUser, DatabaseUserRepository> {

    private DatabaseServerService databaseServerService;
    private List<Database> databases = new ArrayList<>();
    private DatabaseService databaseService;

    @Autowired
    private DatabaseServerRepository databaseServerRepository;
    @Autowired
    private DatabaseRepository databaseRepository;

    @BeforeEach
    @Override
    public void setup() {
        databaseServerService = new DatabaseServerService(databaseServerRepository);
        databaseService = new DatabaseService(databaseRepository, databaseServerRepository);
        super.setup();
    }

    @Override
    @AfterEach
    public void cleanup() {
        super.cleanup();
        databaseRepository.deleteAll();
        databaseServerRepository.deleteAll();
    }

    @Override
    protected void loadTestData() {
        DatabaseServer databaseServer = databaseServerRepository.save(
            new DatabaseServer("Test DB-Server 1", "db-server1.domain.com", "PostgreSQL", 5432,
                "781d4761-7955-42a2-86eb-e593027ad609"));
        databases.add(databaseRepository.save(new Database("DATABASE_1", databaseServer, DatabasePurpose.DEVELOPMENT)));
        databases.add(databaseRepository.save(new Database("DATABASE_2", databaseServer, DatabasePurpose.TRAINING)));
        databases.add(databaseRepository.save(new Database("DATABASE_3", databaseServer, DatabasePurpose.PRODUCTION)));
        databases.add(databaseRepository.save(new Database("DATABASE_4", databaseServer, DatabasePurpose.TEST)));

        testData.add(new DatabaseUser("DB-User-1", "7e82bd03-a4a9-4c12-aed7-d3b3a1f4fdd9", databases.get(0)));
        testData.add(new DatabaseUser("DB-User-2", "c5a04eac-e4d9-4e60-ad2e-fc1eb94b3a51", databases.get(0)));
        testData.add(new DatabaseUser("DB-User-3", "83459d99-6c34-4487-b98d-dcb22e00ce11", databases.get(1)));
    }

    @Override
    protected DatabaseUser createNewEntity() {
        return new DatabaseUser("New DB-User", "b9369b30-fb43-4461-9075-09244da63cc2", databases.get(2));
    }

    @Override
    protected DatabaseUser updateEntity(DatabaseUser entity) {
        entity.setDatabase(databases.get(3));
        entity.setBitwardenAuthUid("00196bff-1ee0-4718-9517-8b1386afa7b2");
        entity.setDisplayName("Updated DB-User");
        return entity;
    }
}
