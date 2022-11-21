package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public abstract class AbstractRepositoryTest<ENTITY extends AbstractEntity, REPOSITORY extends IRepository<ENTITY>> {

    @Autowired
    private REPOSITORY repository;

    @Container
    static PostgreSQLContainer container = new PostgreSQLContainer("postgres:15.1")
        .withDatabaseName("database-manager-testdb")
        .withUsername("postgres")
        .withPassword("postgres");

    static {
        container.start();
    }

    protected List<ENTITY> testData = new ArrayList<>();

    protected abstract void loadTestData();
    protected abstract ENTITY createNewEntity();
    protected abstract ENTITY updateEntity(ENTITY entity);

    @BeforeEach
    public void setup() {
        loadTestData();
        for (ENTITY entity : testData) {
            entity.setId(repository.save(entity).getId());
        }
    }

    @AfterEach
    public void cleanup() {
        repository.deleteAll();
    }

    @Test
    public void testGetAll() {
        List<ENTITY> all = repository.findAll();
        assertEquals(testData.size(), all.size());
        all.forEach(entity -> assertTrue(testData.contains(entity)));
    }

    @Test
    public void testGetOneByKey() {
        testData.forEach(entity -> {
            Optional<ENTITY> optionalEntity = repository.findById(entity.getId());
            assertTrue(optionalEntity.isPresent());
            assertEquals(optionalEntity.get(), entity);
        });
    }

    @Test
    public void testCreate() {
        ENTITY newEntity = createNewEntity();
        ENTITY savedEntity = repository.save(newEntity);
        assertNotNull(savedEntity.getId());
        assertEquals(newEntity, savedEntity);
    }

    @Test
    public void testUpdate() {
        ENTITY updatedEntity = updateEntity(testData.get(0));
        ENTITY savedEntity = repository.save(updatedEntity);
        assertEquals(updatedEntity.getId(), savedEntity.getId());
        assertEquals(updatedEntity, savedEntity);
    }

    @Test
    public void testDelete() {
        ENTITY deletedEntity = testData.get(0);
        repository.delete(deletedEntity);
        assertFalse(repository.findAll().contains(deletedEntity));
    }
}
