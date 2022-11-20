package ch.fhnw.webec.databasemanager.model;

import javax.persistence.Entity;
import java.util.Objects;

@Entity
public class SampleEntity extends AbstractEntity {

    private String test;

    public SampleEntity(String test) {
        this.test = test;
    }

    public SampleEntity() {
    }

    public String getTest() {
        return test;
    }

    public void setTest(String test) {
        this.test = test;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SampleEntity entity = (SampleEntity) o;
        return Objects.equals(getTest(), entity.getTest());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTest());
    }
}
