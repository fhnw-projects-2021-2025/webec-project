package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.AbstractEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IRepository<ENTITY extends AbstractEntity> extends JpaRepository<ENTITY, Integer> {
}
