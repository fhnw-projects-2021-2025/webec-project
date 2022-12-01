package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.repository.AbstractRepositoryTest;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
@SpringBootTest
public class DatabaseUserServiceTest extends AbstractDatabaseServiceTest<DatabaseUser, DatabaseUserRepository, DatabaseUserService> {

    @Override
    protected DatabaseUser createSampleEntity1() {
        return new DatabaseUser("DB-User-1", "4da98968-176c-4ad1-8a91-56f724a5956c", new Database());
    }

    @Override
    protected DatabaseUser createSampleEntity2() {
        return new DatabaseUser("DB-User-2", "6b7caf46-2bcb-433a-b527-d367ad37bb0b", new Database());
    }

    @Override
    protected DatabaseUser createSampleEntity3() {
        return new DatabaseUser("DB-User-3", "c793c1a9-b987-48f6-b45f-9efac6b4b73f", new Database());
    }
}
