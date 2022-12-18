package ch.fhnw.webec.databasemanager;

import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@ContextConfiguration(initializers = TestDatabaseContextInitializer.class)
@SpringBootTest
class DatabasemanagerApplicationTests {

    @Test
    void contextLoads() {
    }

}
