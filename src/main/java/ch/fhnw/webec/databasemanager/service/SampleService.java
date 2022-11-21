package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.SampleEntity;
import ch.fhnw.webec.databasemanager.repository.SampleRepository;
import org.springframework.stereotype.Service;

@Service
public class SampleService extends AbstractDatabaseService<SampleEntity, SampleRepository> {

    public SampleService(SampleRepository repository) {
        super(repository);
    }
}
