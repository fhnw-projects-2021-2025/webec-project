package ch.fhnw.webec.databasemanager.service;

import ch.fhnw.webec.databasemanager.model.SampleEntity;
import ch.fhnw.webec.databasemanager.repository.SampleRepository;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
public class SampleServiceTest extends AbstractDatabaseServiceTest<SampleEntity, SampleRepository, SampleService> {

    @Override
    protected SampleEntity createSampleEntity1() {
        SampleEntity entity = new SampleEntity("sampleEntity1");
        entity.setId(1);
        return entity;
    }

    @Override
    protected SampleEntity createSampleEntity2() {
        SampleEntity entity = new SampleEntity("sampleEntity2");
        entity.setId(2);
        return entity;
    }

    @Override
    protected SampleEntity createSampleEntity3() {
        SampleEntity entity = new SampleEntity("sampleEntity3");
        entity.setId(3);
        return entity;
    }
}
