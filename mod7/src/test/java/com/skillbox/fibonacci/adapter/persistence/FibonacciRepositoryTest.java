package com.skillbox.fibonacci.adapter.persistence;

import com.skillbox.fibonacci.adapter.persistence.entity.FibonacciNumberEntity;
import com.skillbox.fibonacci.support.PostgresTestContainerInitializer;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class FibonacciRepositoryTest extends PostgresTestContainerInitializer {

    @Autowired
    private FibonacciRepository repository;

    @Autowired
    private EntityManager em;

    @Test
    void savesNewNumbers() {
        FibonacciNumberEntity entity = new FibonacciNumberEntity(9, 34L);
        repository.save(entity);
        em.flush();
        em.detach(entity);

        Optional<FibonacciNumberEntity> loaded = repository.findByIndex(9);
        assertTrue(loaded.isPresent());
        assertEquals(9, loaded.get().getIndex());
        assertEquals(34L, loaded.get().getValue());
    }

    @Test
    void findByIndexReturnsSavedNumber() {
        FibonacciNumberEntity entity = new FibonacciNumberEntity(12, 144L);
        repository.save(entity);
        em.flush();
        em.detach(entity);

        Optional<FibonacciNumberEntity> loaded = repository.findByIndex(12);
        assertTrue(loaded.isPresent());
        assertEquals(12, loaded.get().getIndex());
        assertEquals(144L, loaded.get().getValue());
    }

    @Test
    void reinsertingSameIndexDoesNotDuplicate() {
        FibonacciNumberEntity e1 = new FibonacciNumberEntity(15, 610L);
        repository.save(e1);
        em.flush();
        em.detach(e1);

        FibonacciNumberEntity e2 = new FibonacciNumberEntity(15, 610L);
        repository.save(e2);
        em.flush();
        em.detach(e2);

        assertEquals(1, repository.count());
        Optional<FibonacciNumberEntity> loaded = repository.findByIndex(15);
        assertTrue(loaded.isPresent());
        assertEquals(15, loaded.get().getIndex());
        assertEquals(610L, loaded.get().getValue());
    }
}
