package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;

import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ContextConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = TestDatabaseContextInitializer.class)
public class DatabaseServerRepositoryTest extends AbstractRepositoryTest<DatabaseServer, DatabaseServerRepository> {

    @Override
    protected void loadTestData() {
        testData.add(new DatabaseServer("Test DB-Server 1", "db-server1.domain.com", "PostgreSQL", 5432,
                "781d4761-7955-42a2-86eb-e593027ad609"));
        testData.add(new DatabaseServer("Test DB-Server 2", "db-server2.domain.com", "Oracle", 1521,
                "1a298d09-3f64-43a2-9b18-3ac39085ef3c"));
        testData.add(new DatabaseServer("Test DB-Server 3", "db-server3.domain.com", "MySQL", 3306,
                "a98ac6f4-bcf0-4423-a2f9-cdf86f2920fa"));
    }

    @Override
    protected DatabaseServer createNewEntity() {
        return new DatabaseServer("New DB-Server", "db-server.new.domain.com", "PostgreSQL", 5432,
                "c857289b-c5f9-4f97-a316-43f924ab0520");
    }

    @Override
    protected DatabaseServer updateEntity(DatabaseServer entity) {
        entity.setDisplayName("Updated Display-Name");
        entity.setDriver("Updated Driver");
        entity.setHostname("Updated Hostname");
        entity.setPort(9999);
        entity.setBitwardenAuthUid("4c6486a0-8081-4b4f-9ddb-de2aa5d054ab");
        return entity;
    }
}
