package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = TestDatabaseContextInitializer.class)
@SpringBootTest
public class DatabaseUserServiceTest {

    @Autowired
    private DatabaseUserService databaseUserService;

    @MockBean
    private DatabaseUserRepository databaseUserRepository;
    @MockBean
    private DatabaseRepository databaseRepository;

    private static final int VALID_DATABASE_ID = 10;
    private static final int INVALID_DATABASE_ID = 99;

    private final Database database = new Database("DATABASE_1", new DatabaseServer(), DatabasePurpose.DEVELOPMENT);

    private final DatabaseUser databaseUser1 = new DatabaseUser("DATABASE_USER_1",
            "f69c80c1-bad5-408c-bd09-92cadaeb8a1f", database);
    private final DatabaseUser databaseUser2 = new DatabaseUser("DATABASE_USER_2",
            "8cdb919f-afc8-4c56-87e8-5a94d9bfba0e", database);
    private final DatabaseUser databaseUser3 = new DatabaseUser("DATABASE_USER_3",
            "d588e6d7-d8d0-490b-94b4-1fe957ce9c7d", database);

    @Before
    public void setup() {
        database.setId(VALID_DATABASE_ID);
        databaseUser1.setId(1);
        databaseUser2.setId(2);
        databaseUser3.setId(3);

        Mockito.when(databaseUserRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        Mockito.when(databaseUserRepository.findByDatabase(database))
                .thenReturn(Optional.of(List.of(databaseUser1, databaseUser2, databaseUser3)));

        Mockito.when(databaseRepository.findById(any())).thenReturn(Optional.empty());
        Mockito.when(databaseRepository.findById(VALID_DATABASE_ID)).thenReturn(Optional.of(database));
    }

    @Test
    public void testCreateValidItem() {
        Date currentDate = new Date();
        DatabaseUser databaseUser = databaseUserService.create(VALID_DATABASE_ID, "new-user-name");

        assertEquals("new-user-name", databaseUser.getDisplayName());
        assertEquals(VALID_DATABASE_ID, databaseUser.getDatabase().getId());
        assertNotNull(databaseUser.getBitwardenAuthUid());
        assertTrue(currentDate.compareTo(databaseUser.getCreatedOn())
                * databaseUser.getCreatedOn().compareTo(new Date()) >= 0);

        verify(databaseUserRepository, times(1)).save(databaseUser);
    }

    @Test
    public void testCreateInvalidItem() {
        assertThrows(ValidationException.class, () -> databaseUserService.create(VALID_DATABASE_ID, ""));
        assertThrows(InvalidKeyException.class, () -> databaseUserService.create(INVALID_DATABASE_ID, "new-user-name"));

        verify(databaseUserRepository, never()).save(any());
    }

    @Test
    public void testDeleteByValidDatabase() {
        databaseUserService.deleteByDatabaseId(VALID_DATABASE_ID);

        verify(databaseUserRepository, times(1)).deleteAll(List.of(databaseUser1, databaseUser2, databaseUser3));
        verify(databaseRepository, times(1)).findById(VALID_DATABASE_ID);
    }

    @Test
    public void testDeleteByInvalidDatabase() {
        assertThrows(InvalidKeyException.class, () -> databaseUserService.deleteByDatabaseId(INVALID_DATABASE_ID));

        verify(databaseRepository, times(1)).findById(INVALID_DATABASE_ID);
        verify(databaseUserRepository, never()).deleteAll(any());
        verify(databaseUserRepository, never()).deleteById(any());
        verify(databaseUserRepository, never()).delete(any());
    }

    @Test
    public void getDataByValidDatabaseId() {
        List<DatabaseUser> databaseUsers = databaseUserService.getDataByDatabaseId(VALID_DATABASE_ID);

        assertEquals(3, databaseUsers.size());
        assertTrue(databaseUsers.contains(databaseUser1));
        assertTrue(databaseUsers.contains(databaseUser2));
        assertTrue(databaseUsers.contains(databaseUser3));

        verify(databaseUserRepository, times(1)).findByDatabase(database);
        verify(databaseRepository, times(1)).findById(VALID_DATABASE_ID);
    }

    @Test
    public void getDataByInvalidDatabaseId() {
        assertThrows(InvalidKeyException.class, () -> databaseUserService.getDataByDatabaseId(INVALID_DATABASE_ID));

        verify(databaseRepository, times(1)).findById(INVALID_DATABASE_ID);
        verify(databaseUserRepository, never()).findByDatabase(any());
    }
}
