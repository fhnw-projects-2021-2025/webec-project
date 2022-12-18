package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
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
public class DatabaseServiceTest {

    @Autowired
    private DatabaseService databaseService;

    @MockBean
    private DatabaseUserService databaseUserService;
    @MockBean
    private DatabaseRepository databaseRepository;
    @MockBean
    private DatabaseServerRepository databaseServerRepository;

    private final DatabaseServer databaseServer = new DatabaseServer();
    private final Database database1 = new Database("DATABASE_1", databaseServer, DatabasePurpose.DEVELOPMENT);
    private final Database database2 = new Database("DATABASE_2", databaseServer, DatabasePurpose.TRAINING);
    private final Database database3 = new Database("DATABASE_3", databaseServer, DatabasePurpose.PRODUCTION);

    private static final int VALID_DATABASE_SERVER_ID = 1;
    private static final int INVALID_DATABASE_SERVER_ID = 2;
    private static final int INVALID_DATABASE_ID = 999;

    @Before
    public void setup() {
        database1.setId(1);
        database2.setId(2);
        database3.setId(3);
        databaseServer.setId(VALID_DATABASE_SERVER_ID);

        Mockito.when(databaseRepository.findAll()).thenReturn(List.of(database1, database2, database3));
        Mockito.when(databaseRepository.findById(any())).thenReturn(Optional.empty());
        Mockito.when(databaseRepository.findById(1)).thenReturn(Optional.of(database1));
        Mockito.when(databaseRepository.findById(2)).thenReturn(Optional.of(database2));
        Mockito.when(databaseRepository.findById(3)).thenReturn(Optional.of(database3));
        Mockito.when(databaseRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        Mockito.when(databaseRepository.findByDatabaseServer(databaseServer))
                .thenReturn(Optional.of(List.of(database1, database2, database3)));
        Mockito.doNothing().when(databaseRepository).delete(any());

        Mockito.when(databaseUserService.create(any(), any())).thenReturn(new DatabaseUser());
        Mockito.doNothing().when(databaseUserService).deleteByDatabaseId(any());

        Mockito.when(databaseServerRepository.findById(any())).thenReturn(Optional.empty());
        Mockito.when(databaseServerRepository.findById(VALID_DATABASE_SERVER_ID))
                .thenReturn(Optional.of(databaseServer));
    }

    @Test
    public void testGetDataByAll() {
        List<Database> entities = databaseService.getDataByAll();

        assertEquals(3, entities.size());
        assertTrue(entities.contains(database1));
        assertTrue(entities.contains(database2));
        assertTrue(entities.contains(database3));

        verify(databaseRepository, times(1)).findAll();
    }

    @Test
    public void testGetDataByExistingKey() {
        Database entity = databaseService.getDataByKey(database1.getId());

        assertEquals(database1, entity);

        verify(databaseRepository, times(1)).findById(database1.getId());
    }

    @Test
    public void testGetDataByNotExistingKey() {
        assertThrows(InvalidKeyException.class, () -> databaseService.getDataByKey(INVALID_DATABASE_ID));

        verify(databaseRepository, times(1)).findById(INVALID_DATABASE_ID);
    }

    @Test
    public void testCreateValidItem() {
        Date currentDate = new Date();
        DatabaseSaveItem item = new DatabaseSaveItem("new-database", VALID_DATABASE_SERVER_ID, DatabasePurpose.TEST);
        Database database = databaseService.create(item);

        assertEquals(item.sqlName(), database.getSqlName());
        assertEquals(item.databaseServerId(), database.getDatabaseServer().getId());
        assertTrue(currentDate.compareTo(database.getCreatedOn()) * database.getCreatedOn().compareTo(new Date()) >= 0);

        verify(databaseUserService, times(1)).create(database.getId(), item.sqlName());
        verify(databaseRepository, times(1)).save(database);
    }

    @Test
    public void testCreateInvalidItem() {
        assertThrows(ValidationException.class,
                () -> databaseService.create(new DatabaseSaveItem("new-database", VALID_DATABASE_SERVER_ID, null)));
        assertThrows(ValidationException.class,
                () -> databaseService.create(new DatabaseSaveItem("", VALID_DATABASE_SERVER_ID, DatabasePurpose.TEST)));
        assertThrows(ValidationException.class,
                () -> databaseService.create(new DatabaseSaveItem("new-database", null, DatabasePurpose.TEST)));
        assertThrows(InvalidKeyException.class, () -> databaseService
                .create(new DatabaseSaveItem("new-database", INVALID_DATABASE_SERVER_ID, DatabasePurpose.TEST)));

        verify(databaseRepository, never()).save(any());
        verify(databaseUserService, never()).create(any(), any());
    }

    @Test
    public void testSaveValidItem() {
        Date currentDate = new Date();
        DatabaseSaveItem item = new DatabaseSaveItem("updated-database", VALID_DATABASE_SERVER_ID,
                DatabasePurpose.DEVELOPMENT);
        Database database = databaseService.save(database1.getId(), item);

        assertEquals(item.sqlName(), database.getSqlName());
        assertEquals(item.databaseServerId(), database.getDatabaseServer().getId());
        assertTrue(currentDate.compareTo(database.getUpdatedOn()) * database.getUpdatedOn().compareTo(new Date()) >= 0);

        verify(databaseRepository, times(1)).save(database);
    }

    @Test
    public void testSaveInvalidItem() {
        assertThrows(ValidationException.class, () -> databaseService.save(database1.getId(),
                new DatabaseSaveItem("new-database", VALID_DATABASE_SERVER_ID, null)));
        assertThrows(ValidationException.class, () -> databaseService.save(database1.getId(),
                new DatabaseSaveItem("", VALID_DATABASE_SERVER_ID, DatabasePurpose.TEST)));
        assertThrows(ValidationException.class,
                () -> databaseService.save(database1.getId(), new DatabaseSaveItem("new-database", null, null)));
        assertThrows(InvalidKeyException.class, () -> databaseService.save(database1.getId(),
                new DatabaseSaveItem("new-database", INVALID_DATABASE_SERVER_ID, DatabasePurpose.TEST)));
        assertThrows(InvalidKeyException.class, () -> databaseService.save(INVALID_DATABASE_ID,
                new DatabaseSaveItem("new-database", VALID_DATABASE_SERVER_ID, DatabasePurpose.TEST)));

        verify(databaseRepository, never()).save(any());
    }

    @Test
    public void testDeleteByValidId() {
        databaseService.deleteById(database1.getId());

        verify(databaseRepository, times(1)).deleteById(database1.getId());
        verify(databaseUserService, times(1)).deleteByDatabaseId(any());
    }

    @Test
    public void testDeleteByInvalidId() {
        assertThrows(InvalidKeyException.class, () -> databaseService.deleteById(INVALID_DATABASE_ID));

        verify(databaseRepository, never()).deleteById(any());
        verify(databaseUserService, never()).deleteByDatabaseId(any());
    }

    @Test
    public void testDeleteByValidServer() {
        databaseService.deleteByServer(databaseServer);

        verify(databaseRepository, times(3)).deleteById(any());
        verify(databaseUserService, times(3)).deleteByDatabaseId(any());
    }

    @Test
    public void testDeleteByInvalidServer() {
        assertThrows(InvalidKeyException.class, () -> {
            DatabaseServer server = new DatabaseServer();
            server.setId(INVALID_DATABASE_SERVER_ID);
            databaseService.deleteByServer(server);
        });

        verify(databaseRepository, never()).deleteById(any());
        verify(databaseUserService, never()).deleteByDatabaseId(any());
    }
}
