package ch.fhnw.webec.databasemanager.controller;

import ch.fhnw.webec.databasemanager.common.DateUtility;
import ch.fhnw.webec.databasemanager.dto.DatabaseDisplayItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseSaveItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseServerSaveItem;
import ch.fhnw.webec.databasemanager.dto.DatabaseUserDisplayItem;
import ch.fhnw.webec.databasemanager.model.Database;
import ch.fhnw.webec.databasemanager.model.DatabasePurpose;
import ch.fhnw.webec.databasemanager.model.DatabaseServer;
import ch.fhnw.webec.databasemanager.model.DatabaseUser;
import ch.fhnw.webec.databasemanager.setup.TestDatabaseContextInitializer;
import ch.fhnw.webec.databasemanager.repository.DatabaseRepository;
import ch.fhnw.webec.databasemanager.repository.DatabaseServerRepository;
import ch.fhnw.webec.databasemanager.repository.DatabaseUserRepository;
import ch.fhnw.webec.databasemanager.service.DatabaseServerService;
import ch.fhnw.webec.databasemanager.service.DatabaseService;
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
public class DatabaseApiControllerIntegrationTest {

    @Autowired
    TestRestTemplate template;

    @Autowired
    DatabaseService databaseService;
    @Autowired
    DatabaseServerService databaseServerService;

    @Autowired
    DatabaseRepository databaseRepository;
    @Autowired
    DatabaseServerRepository databaseServerRepository;
    @Autowired
    DatabaseUserRepository databaseUserRepository;

    private DatabaseServer databaseServer1;
    private DatabaseServer databaseServer2;
    private Database database1;
    private Database database2;
    private Database database3;

    private static final int INVALID_DATABASE_ID = 9999;
    private static final int INVALID_DATABASE_SERVER_ID = 9999;

    @Before
    public void setup() {
        databaseUserRepository.deleteAll();
        databaseRepository.deleteAll();
        databaseServerRepository.deleteAll();

        databaseServer1 = databaseServerService.create(new DatabaseServerSaveItem("DB-Server-1", "db.server1.com",
                "postgres", 5432, "8296e506-1993-447a-8166-cc15a3034d67"));
        databaseServer2 = databaseServerService.create(new DatabaseServerSaveItem("DB-Server-2", "db.server2.com",
                "oracle", 1521, "15adbe10-4982-45fc-a16c-4db938e8e2c5"));

        database1 = databaseService
                .create(new DatabaseSaveItem("Database-1", databaseServer1.getId(), DatabasePurpose.DEVELOPMENT));
        database2 = databaseService
                .create(new DatabaseSaveItem("Database-2", databaseServer1.getId(), DatabasePurpose.TEST));
        database3 = databaseService
                .create(new DatabaseSaveItem("Database-3", databaseServer2.getId(), DatabasePurpose.TRAINING));
    }

    @After
    public void cleanup() {
        databaseUserRepository.deleteAll();
        databaseRepository.deleteAll();
        databaseServerRepository.deleteAll();
    }

    @Test
    public void testGetDatabases() {
        ResponseEntity<List<DatabaseDisplayItem>> response = template.exchange("/api/databases", HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(3, Objects.requireNonNull(response.getBody()).size());

        assertDatabaseEquals(database1, Objects.requireNonNull(response.getBody()).get(0));
        assertDatabaseEquals(database2, Objects.requireNonNull(response.getBody()).get(1));
        assertDatabaseEquals(database3, Objects.requireNonNull(response.getBody()).get(2));
    }

    @Test
    public void testGetDatabaseWithValidId() {
        ResponseEntity<DatabaseItem> response = template.exchange("/api/databases/" + database1.getId(), HttpMethod.GET,
                null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertDatabaseEquals(database1, Objects.requireNonNull(response.getBody()));
    }

    @Test
    public void testGetDatabaseWithInvalidId() {
        ResponseEntity<String> response = template.exchange("/api/databases/" + INVALID_DATABASE_ID, HttpMethod.GET,
                null, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    public void testGetDatabaseUsersWithValidId() {
        ResponseEntity<List<DatabaseUserDisplayItem>> response = template.exchange(
                "/api/databases/" + database1.getId() + "/users", HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(database1.getDatabaseUsers().size(), Objects.requireNonNull(response.getBody()).size());

        for (int index = 0; index < database1.getDatabaseUsers().size(); index++) {
            DatabaseUser databaseUser = database1.getDatabaseUsers().get(index);
            DatabaseUserDisplayItem displayItem = Objects.requireNonNull(response.getBody()).get(index);

            assertEquals(databaseUser.getDisplayName(), displayItem.displayName());
            assertEquals(DateUtility.formatDateTime(databaseUser.getCreatedOn()), displayItem.createdOn());
            assertEquals(DateUtility.formatDateTime(databaseUser.getUpdatedOn()), displayItem.updatedOn());
        }
    }

    @Test
    public void testGetDatabaseUsersWithInvalidId() {
        ResponseEntity<String> response = template.exchange("/api/databases/" + INVALID_DATABASE_ID + "/users",
                HttpMethod.GET, null, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DirtiesContext
    public void testCreateDatabaseWithValidData() {
        DatabaseSaveItem saveItem = new DatabaseSaveItem("New-Database", databaseServer2.getId(), DatabasePurpose.TEST);
        ResponseEntity<Integer> createDatabaseResponse = template.exchange(RequestEntity
                .put("/api/databases/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), Integer.class);

        ResponseEntity<DatabaseItem> getDatabaseResponse = template.exchange(
                "/api/databases/" + createDatabaseResponse.getBody(), HttpMethod.GET, null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, createDatabaseResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getDatabaseResponse.getStatusCode());
        assertDatabaseEquals(saveItem, Objects.requireNonNull(getDatabaseResponse.getBody()));
    }

    @Test
    public void testCreateDatabaseWithInvalidData() {
        DatabaseSaveItem saveItem = new DatabaseSaveItem("", null, null);
        ResponseEntity<String> createDatabaseResponse = template.exchange(RequestEntity
                .put("/api/databases/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, createDatabaseResponse.getStatusCode());
    }

    @Test
    public void testCreateDatabaseWithInvalidDatabaseServerId() {
        DatabaseSaveItem saveItem = new DatabaseSaveItem("New-Database", INVALID_DATABASE_SERVER_ID,
                DatabasePurpose.TEST);
        ResponseEntity<String> createDatabaseResponse = template.exchange(RequestEntity
                .put("/api/databases/create")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, createDatabaseResponse.getStatusCode());
    }

    @Test
    @DirtiesContext
    public void testSaveDatabaseWithValidData() {
        DatabaseSaveItem saveItem = new DatabaseSaveItem("Updated-Database", databaseServer2.getId(),
                DatabasePurpose.PRODUCTION);
        ResponseEntity<Object> saveDatabaseResponse = template.exchange(RequestEntity
                .post("/api/databases/" + database1.getId() + "/save")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), Object.class);

        ResponseEntity<DatabaseItem> getDatabaseResponse = template.exchange("/api/databases/" + database1.getId(),
                HttpMethod.GET, null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.OK, saveDatabaseResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getDatabaseResponse.getStatusCode());
        assertDatabaseEquals(saveItem, Objects.requireNonNull(getDatabaseResponse.getBody()));
    }

    @Test
    public void testSaveDatabaseWithInvalidData() {
        DatabaseSaveItem saveItem = new DatabaseSaveItem("", null, null);
        ResponseEntity<String> saveDatabaseResponse = template.exchange(RequestEntity
                .post("/api/databases/" + database1.getId() + "/save")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), String.class);

        ResponseEntity<DatabaseItem> getDatabaseResponse = template.exchange("/api/databases/" + database1.getId(),
                HttpMethod.GET, null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.BAD_REQUEST, saveDatabaseResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getDatabaseResponse.getStatusCode());
        assertDatabaseEquals(database1, Objects.requireNonNull(getDatabaseResponse.getBody()));
    }

    @Test
    public void testSaveDatabaseWithInvalidServerId() {
        DatabaseSaveItem saveItem = new DatabaseSaveItem("Updated-Database", INVALID_DATABASE_SERVER_ID,
                DatabasePurpose.PRODUCTION);
        ResponseEntity<String> saveDatabaseResponse = template.exchange(RequestEntity
                .post("/api/databases/" + database1.getId() + "/save")
                .contentType(MediaType.APPLICATION_JSON)
                .body(saveItem), String.class);

        ResponseEntity<DatabaseItem> getDatabaseResponse = template.exchange("/api/databases/" + database1.getId(),
                HttpMethod.GET, null, new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.BAD_REQUEST, saveDatabaseResponse.getStatusCode());
        assertEquals(HttpStatus.OK, getDatabaseResponse.getStatusCode());
        assertDatabaseEquals(database1, Objects.requireNonNull(getDatabaseResponse.getBody()));
    }

    @Test
    public void testDeleteDatabaseWithValidId() {
        ResponseEntity<Object> deleteDatabaseResponse = template.exchange(
                "/api/databases/" + database1.getId() + "/delete", HttpMethod.DELETE, null,
                new ParameterizedTypeReference<>() {
                });
        ResponseEntity<String> getDatabaseResponse = template.exchange("/api/databases/" + database1.getId(),
                HttpMethod.GET, null, String.class);

        assertEquals(HttpStatus.OK, deleteDatabaseResponse.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, getDatabaseResponse.getStatusCode());
    }

    @Test
    public void testDeleteDatabaseWithInvalidId() {
        ResponseEntity<String> deleteDatabaseResponse = template.exchange(
                "/api/databases/" + INVALID_DATABASE_ID + "/delete", HttpMethod.DELETE, null,
                new ParameterizedTypeReference<>() {
                });

        assertEquals(HttpStatus.BAD_REQUEST, deleteDatabaseResponse.getStatusCode());
    }

    public void assertDatabaseEquals(Database database, DatabaseDisplayItem displayItem) {
        assertEquals(database.getId(), displayItem.id());
        assertEquals(database.getSqlName(), displayItem.sqlName());
        assertEquals(database.getDatabaseServer().getDisplayName(), displayItem.server());
        assertEquals(database.getDatabasePurpose(), displayItem.purpose());
        assertEquals(DateUtility.formatDateTime(database.getCreatedOn()), displayItem.createdOn());
        assertEquals(DateUtility.formatDateTime(database.getUpdatedOn()), displayItem.updatedOn());
    }

    public void assertDatabaseEquals(Database database, DatabaseItem item) {
        assertEquals(database.getId(), item.id());
        assertEquals(database.getSqlName(), item.sqlName());
        assertEquals(database.getDatabaseServer().getId(), item.databaseServerId());
        assertEquals(database.getDatabasePurpose(), item.purpose());
    }

    private void assertDatabaseEquals(DatabaseSaveItem saveItem, DatabaseItem item) {
        assertEquals(saveItem.sqlName(), item.sqlName());
        assertEquals(saveItem.databaseServerId(), item.databaseServerId());
        assertEquals(saveItem.purpose(), item.purpose());
    }
}
