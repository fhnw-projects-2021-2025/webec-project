package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.common.InvalidKeyException;
import ch.fhnw.webec.databasemanager.common.ValidationException;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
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
public class DatabaseServerServiceTest {

    @Autowired
    private DatabaseServerService databaseServerService;

    @MockBean
    private DatabaseServerRepository databaseServerRepository;
    @MockBean
    private DatabaseService databaseService;

    private final DatabaseServer databaseServer1 = new DatabaseServer("Test DB-Server 1", "db-server1.domain.com",
            "PostgreSQL", 5432, "781d4761-7955-42a2-86eb-e593027ad609");
    private final DatabaseServer databaseServer2 = new DatabaseServer("Test DB-Server 2", "db-server2.domain.com",
            "Oracle", 1521, "1a298d09-3f64-43a2-9b18-3ac39085ef3c");
    private final DatabaseServer databaseServer3 = new DatabaseServer("Test DB-Server 3", "db-server3.domain.com",
            "MySQL", 3306, "a98ac6f4-bcf0-4423-a2f9-cdf86f2920fa");

    private static final int INVALID_DATABASE_SERVER_ID = 99;

    @Before
    public void setup() {
        databaseServer1.setId(1);
        databaseServer2.setId(2);
        databaseServer3.setId(3);

        Mockito.when(databaseServerRepository.findAll())
                .thenReturn(List.of(databaseServer1, databaseServer2, databaseServer3));
        Mockito.when(databaseServerRepository.findById(any())).thenReturn(Optional.empty());
        Mockito.when(databaseServerRepository.findById(1)).thenReturn(Optional.of(databaseServer1));
        Mockito.when(databaseServerRepository.findById(2)).thenReturn(Optional.of(databaseServer2));
        Mockito.when(databaseServerRepository.findById(3)).thenReturn(Optional.of(databaseServer3));
        Mockito.when(databaseServerRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        Mockito.doNothing().when(databaseServerRepository).delete(any());

        Mockito.doNothing().when(databaseService).deleteByServer(any());
    }

    @Test
    public void testGetDataByAll() {
        List<DatabaseServer> databaseServers = databaseServerService.getDataByAll();

        assertEquals(3, databaseServers.size());
        assertTrue(databaseServers.contains(databaseServer1));
        assertTrue(databaseServers.contains(databaseServer2));
        assertTrue(databaseServers.contains(databaseServer3));

        verify(databaseServerRepository, times(1)).findAll();
    }

    @Test
    public void testGetDataByExistingKey() {
        DatabaseServer databaseServer = databaseServerService.getDataByKey(databaseServer1.getId());

        assertEquals(databaseServer1, databaseServer);

        verify(databaseServerRepository, times(1)).findById(databaseServer1.getId());
    }

    @Test
    public void testGetDataByNotExistingKey() {
        assertThrows(InvalidKeyException.class, () -> databaseServerService.getDataByKey(INVALID_DATABASE_SERVER_ID));

        verify(databaseServerRepository, times(1)).findById(INVALID_DATABASE_SERVER_ID);
    }

    @Test
    public void testCreateValidItem() {
        Date currentDate = new Date();
        DatabaseServerSaveItem item = new DatabaseServerSaveItem("new-db-server", "hostname.com", "postgres", 5432,
                "ec51cf9f-a088-426b-ab60-0f788d21ed90");
        DatabaseServer databaseServer = databaseServerService.create(item);

        assertEquals(item.displayName(), databaseServer.getDisplayName());
        assertEquals(item.hostname(), databaseServer.getHostname());
        assertEquals(item.driver(), databaseServer.getDriver());
        assertEquals(item.port(), databaseServer.getPort());
        assertEquals(item.bitwardenAuthUid(), databaseServer.getBitwardenAuthUid());
        assertTrue(currentDate.compareTo(databaseServer.getCreatedOn())
                * databaseServer.getCreatedOn().compareTo(new Date()) >= 0);

        verify(databaseServerRepository, times(1)).save(databaseServer);
    }

    @Test
    public void testCreateInvalidItem() {
        assertThrows(ValidationException.class, () -> databaseServerService.create(new DatabaseServerSaveItem("",
                "hostname.com", "postgres", 5432, "ec51cf9f-a088-426b-ab60-0f788d21ed90")));
        assertThrows(ValidationException.class,
                () -> databaseServerService.create(new DatabaseServerSaveItem("new-db-server", "", "postgres", 5432,
                        "ec51cf9f-a088-426b-ab60-0f788d21ed90")));
        assertThrows(ValidationException.class,
                () -> databaseServerService.create(new DatabaseServerSaveItem("new-db-server", "hostname.com", "", 5432,
                        "ec51cf9f-a088-426b-ab60-0f788d21ed90")));
        assertThrows(ValidationException.class,
                () -> databaseServerService.create(new DatabaseServerSaveItem("new-db-server", "hostname.com",
                        "postgres", null, "ec51cf9f-a088-426b-ab60-0f788d21ed90")));
        assertThrows(ValidationException.class, () -> databaseServerService
                .create(new DatabaseServerSaveItem("new-db-server", "hostname.com", "postgres", 5432, "")));

        verify(databaseServerRepository, never()).save(any());
    }

    @Test
    public void testSaveValidItem() {
        Date currentDate = new Date();
        DatabaseServerSaveItem item = new DatabaseServerSaveItem("updated-db-server", "updated.hostname.com", "oracle",
                1521, "fce7cb9c-2181-4ca7-ae0b-7b66a7a4b477");
        DatabaseServer databaseServer = databaseServerService.save(databaseServer1.getId(), item);

        assertEquals(item.displayName(), databaseServer.getDisplayName());
        assertEquals(item.hostname(), databaseServer.getHostname());
        assertEquals(item.driver(), databaseServer.getDriver());
        assertEquals(item.port(), databaseServer.getPort());
        assertEquals(item.bitwardenAuthUid(), databaseServer.getBitwardenAuthUid());
        assertTrue(currentDate.compareTo(databaseServer.getUpdatedOn())
                * databaseServer.getUpdatedOn().compareTo(new Date()) >= 0);

        verify(databaseServerRepository, times(1)).save(databaseServer);
    }

    @Test
    public void testSaveInvalidItem() {
        assertThrows(ValidationException.class,
                () -> databaseServerService.save(databaseServer1.getId(), new DatabaseServerSaveItem("",
                        "updated.hostname.com", "oracle", 1521, "fce7cb9c-2181-4ca7-ae0b-7b66a7a4b477")));
        assertThrows(ValidationException.class,
                () -> databaseServerService.save(databaseServer1.getId(), new DatabaseServerSaveItem(
                        "updated-db-server", "", "oracle", 1521, "fce7cb9c-2181-4ca7-ae0b-7b66a7a4b477")));
        assertThrows(ValidationException.class,
                () -> databaseServerService.save(databaseServer1.getId(),
                        new DatabaseServerSaveItem("updated-db-server", "updated.hostname.com", "", 1521,
                                "fce7cb9c-2181-4ca7-ae0b-7b66a7a4b477")));
        assertThrows(ValidationException.class,
                () -> databaseServerService.save(databaseServer1.getId(),
                        new DatabaseServerSaveItem("updated-db-server", "updated.hostname.com", "oracle", null,
                                "fce7cb9c-2181-4ca7-ae0b-7b66a7a4b477")));
        assertThrows(ValidationException.class, () -> databaseServerService.save(databaseServer1.getId(),
                new DatabaseServerSaveItem("updated-db-server", "updated.hostname.com", "oracle", 1521, "")));
        assertThrows(InvalidKeyException.class,
                () -> databaseServerService.save(INVALID_DATABASE_SERVER_ID,
                        new DatabaseServerSaveItem("updated-db-server", "updated.hostname.com", "oracle", 1521,
                                "fce7cb9c-2181-4ca7-ae0b-7b66a7a4b477")));

        verify(databaseServerRepository, never()).save(any());
    }

    @Test
    public void testDeleteByValidId() {
        databaseServerService.deleteById(databaseServer1.getId());

        verify(databaseServerRepository, times(1)).deleteById(databaseServer1.getId());
        verify(databaseService, times(1)).deleteByServer(databaseServer1);
    }

    @Test
    public void testDeleteByInvalidId() {
        assertThrows(InvalidKeyException.class, () -> databaseServerService.deleteById(INVALID_DATABASE_SERVER_ID));

        verify(databaseServerRepository, never()).deleteById(databaseServer1.getId());
        verify(databaseService, never()).deleteByServer(databaseServer1);
    }
}
