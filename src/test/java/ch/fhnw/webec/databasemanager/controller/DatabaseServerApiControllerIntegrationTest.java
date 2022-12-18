package ch.fhnw.webec.databasemanager.controller;

import ch.fhnw.webec.databasemanager.common.DateUtility;
import ch.fhnw.webec.databasemanager.common.FormatUtility;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerDisplayItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@ContextConfiguration(initializers = TestDatabaseContextInitializer.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DatabaseServerApiControllerIntegrationTest {

    @Autowired
    TestRestTemplate template;

    @Autowired
    DatabaseServerService databaseServerService;

    @Autowired
    DatabaseServerRepository databaseServerRepository;

    private DatabaseServer databaseServer1;
    private DatabaseServer databaseServer2;

    private static final int INVALID_DATABASE_SERVER_ID = 9999;

    @Before
    public void setup() {
        databaseServerRepository.deleteAll();
        databaseServer1 = databaseServerService.create(new DatabaseServerSaveItem("DB-Server-1", "db.server1.com",
                "postgres", 5432, "8296e506-1993-447a-8166-cc15a3034d67"));
        databaseServer2 = databaseServerService.create(new DatabaseServerSaveItem("DB-Server-2", "db.server2.com",
                "oracle", 1521, "15adbe10-4982-45fc-a16c-4db938e8e2c5"));
    }

    @After
    public void cleanup() {
        databaseServerRepository.deleteAll();
    }

    @Test
    public void testGetDatabaseServers() {
        ResponseEntity<List<DatabaseServerDisplayItem>> response = template.exchange("/api/servers", HttpMethod.GET,
                null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, Objects.requireNonNull(response.getBody()).size());
        assertDatabaseServerEquals(databaseServer1, Objects.requireNonNull(response.getBody()).get(0));
        assertDatabaseServerEquals(databaseServer2, Objects.requireNonNull(response.getBody()).get(1));
    }

    @Test
    public void testGetDatabaseServerValidId() {
        ResponseEntity<DatabaseServerItem> response = template.exchange("/api/servers/" + databaseServer1.getId(),
                HttpMethod.GET, null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertDatabaseServerEquals(databaseServer1, Objects.requireNonNull(response.getBody()));
    }

    @Test
    public void testGetDatabaseServerInvalidId() {
        ResponseEntity<String> response = template.exchange("/api/servers/" + INVALID_DATABASE_SERVER_ID,
                HttpMethod.GET, null, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DirtiesContext
    public void testCreateDatabaseServerWithValidData() {
        DatabaseServerSaveItem saveItem = new DatabaseServerSaveItem("New-DB-Server", "db.new.server", "Postgres", 5432,
                "5643d57e-9f26-4e28-894e-02ea128cabf4");
        ResponseEntity<Integer> createServerResponse = template.exchange(RequestEntity
                .put("/api/servers/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), Integer.class);

        ResponseEntity<DatabaseServerItem> getServerResponse = template.exchange(
                "/api/servers/" + createServerResponse.getBody(), HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, createServerResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getServerResponse.getStatusCode());
        assertDatabaseServerEquals(saveItem, Objects.requireNonNull(getServerResponse.getBody()));
    }

    @Test
    public void testCreateDatabaseServerWithInvalidData() {
        DatabaseServerSaveItem saveItem = new DatabaseServerSaveItem("", "", "", null, "");
        ResponseEntity<String> createServerResponse = template.exchange(RequestEntity
                .put("/api/servers/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, createServerResponse.getStatusCode());
    }

    @Test
    @DirtiesContext
    public void testSaveDatabaseServerWithValidData() {
        DatabaseServerSaveItem saveItem = new DatabaseServerSaveItem("New-DB-Server", "db.new.server", "Postgres", 5432,
                "5643d57e-9f26-4e28-894e-02ea128cabf4");
        ResponseEntity<Object> saveServerResponse = template.exchange(RequestEntity
                .post("/api/servers/" + databaseServer1.getId() + "/save")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), Object.class);

        ResponseEntity<DatabaseServerItem> getServerResponse = template.exchange(
                "/api/servers/" + databaseServer1.getId(), HttpMethod.GET, null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, saveServerResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getServerResponse.getStatusCode());
        assertDatabaseServerEquals(saveItem, Objects.requireNonNull(getServerResponse.getBody()));
    }

    @Test
    public void testSaveDatabaseServerWithInvalidData() {
        DatabaseServerSaveItem saveItem = new DatabaseServerSaveItem("", "", "", null, "");
        ResponseEntity<String> saveServerResponse = template.exchange(RequestEntity
                .post("/api/servers/" + databaseServer1.getId() + "/save")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), String.class);

        ResponseEntity<DatabaseServerItem> getServerResponse = template.exchange(
                "/api/servers/" + databaseServer1.getId(), HttpMethod.GET, null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.BAD_REQUEST, saveServerResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getServerResponse.getStatusCode());
        assertDatabaseServerEquals(databaseServer1, Objects.requireNonNull(getServerResponse.getBody()));
    }

    @Test
    @DirtiesContext
    public void testDeleteDatabaseServerWithValidId() {
        ResponseEntity<Object> deleteServerResponse = template.exchange(
                "/api/servers/" + databaseServer1.getId() + "/delete", HttpMethod.DELETE, null,
                new ParameterizedTypeReference<>() {
                });
        ResponseEntity<String> getServerResponse = template.exchange("/api/servers/" + databaseServer1.getId(),
                HttpMethod.GET, null, String.class);

        assertEquals(HttpStatus.OK, deleteServerResponse.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, getServerResponse.getStatusCode());
    }

    @Test
    public void testDeleteDatabaseServerWithInvalidId() {
        ResponseEntity<String> deleteServerResponse = template.exchange(
                "/api/servers/" + INVALID_DATABASE_SERVER_ID + "/delete", HttpMethod.DELETE, null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.BAD_REQUEST, deleteServerResponse.getStatusCode());
    }

    private void assertDatabaseServerEquals(DatabaseServer databaseServer, DatabaseServerDisplayItem displayItem) {
        assertEquals(databaseServer.getId(), displayItem.id());
        assertEquals(databaseServer.getDisplayName(), displayItem.displayName());
        assertEquals(databaseServer.getDatabases().size(), displayItem.numberOfDatabases());
        assertEquals(FormatUtility.formatConnectionString(databaseServer), displayItem.connectionString());
        assertEquals(DateUtility.formatDateTime(databaseServer.getCreatedOn()), displayItem.createdOn());
        assertEquals(DateUtility.formatDateTime(databaseServer.getUpdatedOn()), displayItem.updatedOn());
    }

    private void assertDatabaseServerEquals(DatabaseServer databaseServer, DatabaseServerItem displayItem) {
        assertEquals(databaseServer.getId(), displayItem.id());
        assertEquals(databaseServer.getDisplayName(), displayItem.displayName());
        assertEquals(databaseServer.getHostname(), displayItem.hostname());
        assertEquals(databaseServer.getDriver(), displayItem.driver());
        assertEquals(databaseServer.getPort(), displayItem.port());
        assertEquals(databaseServer.getBitwardenAuthUid(), displayItem.bitwardenAuthUid());
    }

    private void assertDatabaseServerEquals(DatabaseServerSaveItem saveItem, DatabaseServerItem item) {
        assertEquals(saveItem.displayName(), item.displayName());
        assertEquals(saveItem.hostname(), item.hostname());
        assertEquals(saveItem.driver(), item.driver());
        assertEquals(saveItem.port(), item.port());
        assertEquals(saveItem.bitwardenAuthUid(), item.bitwardenAuthUid());
    }
}
