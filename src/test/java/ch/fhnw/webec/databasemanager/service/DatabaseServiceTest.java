package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.repository.AbstractRepositoryTest;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
@SpringBootTest
public class DatabaseServiceTest extends AbstractDatabaseServiceTest<Database, DatabaseRepository, DatabaseService> {

    @Override
    protected Database createSampleEntity1() {
        return new Database("DATABASE_1", new DatabaseServer(), DatabasePurpose.DEVELOPMENT);
    }

    @Override
    protected Database createSampleEntity2() {
        return new Database("DATABASE_2", new DatabaseServer(), DatabasePurpose.TRAINING);
    }

    @Override
    protected Database createSampleEntity3() {
        return new Database("DATABASE_3", new DatabaseServer(), DatabasePurpose.PRODUCTION);
    }
}
