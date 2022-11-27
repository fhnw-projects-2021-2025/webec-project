package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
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
public class DatabaseRepositoryTest extends AbstractRepositoryTest<Database, DatabaseRepository> {

    private List<DatabaseServer> databaseServers = new ArrayList<>();
    @Autowired
    private DatabaseServerRepository databaseServerRepository;
    private DatabaseServerService databaseServerService;

    @BeforeEach
    @Override
    public void setup() {
        databaseServerService = new DatabaseServerService(databaseServerRepository);
        super.setup();
    }

    @AfterEach
    @Override
    public void cleanup() {
        super.cleanup();
        databaseServerRepository.deleteAll();
    }

    @Override
    protected void loadTestData() {
        databaseServers.add(databaseServerService.create(new DatabaseServer("Test DB-Server 1", "db-server1.domain.com", "PostgreSQL", 5432, "781d4761-7955-42a2-86eb-e593027ad609")));
        databaseServers.add(databaseServerService.create(new DatabaseServer("Test DB-Server 2", "db-server2.domain.com", "Oracle", 1521, "1a298d09-3f64-43a2-9b18-3ac39085ef3c")));
        databaseServers.add(databaseServerService.create(new DatabaseServer("Test DB-Server 3", "db-server3.domain.com", "MySQL", 3306, "a98ac6f4-bcf0-4423-a2f9-cdf86f2920fa")));

        testData.add(new Database("DATABASE_1", databaseServers.get(0), DatabasePurpose.DEVELOPMENT));
        testData.add(new Database("DATABASE_2", databaseServers.get(0), DatabasePurpose.TEST));
        testData.add(new Database("DATABASE_3", databaseServers.get(1), DatabasePurpose.TRAINING));
        testData.add(new Database("DATABASE_4", databaseServers.get(1), DatabasePurpose.PRODUCTION));
    }

    @Override
    protected Database createNewEntity() {
        return new Database("NEW_DATABASE", databaseServers.get(2), DatabasePurpose.DEVELOPMENT);
    }

    @Override
    protected Database updateEntity(Database entity) {
        entity.setDatabaseServer(databaseServers.get(0));
        entity.setDatabasePurpose(DatabasePurpose.TEST);
        entity.setSqlName("UPDATED_DATABASE");
        return entity;
    }
}
