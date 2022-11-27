package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.repository.AbstractRepositoryTest;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
@SpringBootTest
public class DatabaseServerServiceTest extends AbstractDatabaseServiceTest<DatabaseServer, DatabaseServerRepository, DatabaseServerService> {

    @Override
    protected DatabaseServer createSampleEntity1() {
        return new DatabaseServer("Test DB-Server 1", "db-server1.domain.com", "PostgreSQL", 5432, "781d4761-7955-42a2-86eb-e593027ad609");
    }

    @Override
    protected DatabaseServer createSampleEntity2() {
        return new DatabaseServer("Test DB-Server 2", "db-server2.domain.com", "Oracle", 1521, "1a298d09-3f64-43a2-9b18-3ac39085ef3c");
    }

    @Override
    protected DatabaseServer createSampleEntity3() {
        return new DatabaseServer("Test DB-Server 3", "db-server3.domain.com", "MySQL", 3306, "a98ac6f4-bcf0-4423-a2f9-cdf86f2920fa");
    }
}
