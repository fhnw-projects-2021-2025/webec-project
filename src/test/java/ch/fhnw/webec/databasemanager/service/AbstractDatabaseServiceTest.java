package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import ch.fhnw.webec.databasemanager.repository.IRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

public abstract class AbstractDatabaseServiceTest<ENTITY extends AbstractEntity, REPOSITORY extends IRepository<ENTITY>, SERVICE extends AbstractDatabaseService<ENTITY, REPOSITORY>> {

    @Autowired
    private SERVICE service;

    @MockBean
    private REPOSITORY repository;

    protected ENTITY entity1 = createSampleEntity1();
    protected ENTITY entity2 = createSampleEntity2();
    protected ENTITY entity3 = createSampleEntity3();

    protected abstract ENTITY createSampleEntity1();
    protected abstract ENTITY createSampleEntity2();
    protected abstract ENTITY createSampleEntity3();

    @Before
    public void setup() {
        Mockito.when(repository.findAll()).thenReturn(List.of(entity1, entity2, entity3));
        Mockito.when(repository.findById(1)).thenReturn(Optional.of(entity1));
        Mockito.when(repository.findById(2)).thenReturn(Optional.of(entity2));
        Mockito.when(repository.findById(3)).thenReturn(Optional.of(entity3));
        Mockito.when(repository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        Mockito.doNothing().when(repository).delete(any());
    }

    @Test
    public void testGetDataByAll() {
        List<ENTITY> entities = service.getDataByAll();
        assertEquals(3, entities.size());
        assertTrue(entities.contains(entity1));
        assertTrue(entities.contains(entity2));
        assertTrue(entities.contains(entity3));
    }

    @Test
    public void testGetDataByKey() {
        Optional<ENTITY> entity = service.getDataByKey(1);
        assertTrue(entity.isPresent());
        assertEquals(entity1, entity.get());
    }

    @Test
    public void testCreate() {
        Date currentDate = new Date();
        ENTITY savedEntity = service.create(entity1);
        assertNotNull(savedEntity.getCreatedOn());
        assertTrue(currentDate.compareTo(savedEntity.getCreatedOn()) * savedEntity.getCreatedOn().compareTo(new Date()) >= 0);
    }

    @Test
    public void testUpdate() {
        Date currentDate = new Date();
        ENTITY savedEntity = service.update(entity1);
        assertNotNull(savedEntity.getUpdatedOn());
        assertTrue(currentDate.compareTo(savedEntity.getUpdatedOn()) * savedEntity.getUpdatedOn().compareTo(new Date()) >= 0);
    }

    @Test
    public void testDelete() {
        service.delete(entity1);
    }
}
