package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.repository.AbstractRepositoryTest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = AbstractRepositoryTest.TestDatabaseContextInitializer.class)
@SpringBootTest
public class DatabaseServerServiceTest {

    @Test
    public void test() {
    }
}
