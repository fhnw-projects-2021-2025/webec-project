package ch.fhnw.webec.databasemanager;

import ch.fhnw.webec.databasemanager.repository.AbstractRepositoryTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
@SpringBootTest
class DatabasemanagerApplicationTests {

	@Test
	void contextLoads() {
	}

}
