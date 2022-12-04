package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import ch.fhnw.webec.databasemanager.repository.IRepository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public abstract class AbstractDatabaseService<ENTITY extends AbstractEntity, REPOSITORY extends IRepository<ENTITY>> {

    protected final REPOSITORY repository;

    public AbstractDatabaseService(REPOSITORY repository) {
        this.repository = repository;
    }

    public Optional<ENTITY> getDataByKey(Integer key) {
        return repository.findById(key);
    }

    public List<ENTITY> getDataByAll() {
        return repository.findAll();
    }

    public ENTITY create(ENTITY entity) {
        entity.setCreatedOn(new Date());
        return repository.save(entity);
    }

    public ENTITY update(ENTITY entity) {
        entity.setUpdatedOn(new Date());
        return repository.save(entity);
    }

    public void delete(ENTITY entity) {
        repository.delete(entity);
    }

    public void deleteById(Integer id) {
        repository.deleteById(id);
    }
}
