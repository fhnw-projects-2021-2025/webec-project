package ch.fhnw.webec.databasemanager.repository;

import ch.fhnw.webec.databasemanager.model.SampleEntity;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class SampleRepositoryTest extends AbstractRepositoryTest<SampleEntity, SampleRepository> {

    @Override
    public void loadTestData() {
        testData.add(new SampleEntity("sample1"));
        testData.add(new SampleEntity("sample2"));
        testData.add(new SampleEntity("sample3"));
    }

    @Override
    protected SampleEntity createNewEntity() {
        return new SampleEntity("newSample");
    }

    @Override
    protected SampleEntity updateEntity(SampleEntity entity) {
        entity.setTest("updatedSample");
        return entity;
    }
}
