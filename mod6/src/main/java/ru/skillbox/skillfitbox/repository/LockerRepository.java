package ru.skillbox.skillfitbox.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import ru.skillbox.skillfitbox.entity.Locker;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Slf4j
public class LockerRepository {
    @PersistenceContext
    private EntityManager em;

    public Locker findById(UUID id) {
        List<Locker> result = em.createQuery(
                        "select l from Locker l left join fetch l.client where l.id = :id",
                        Locker.class)
                .setParameter("id", id)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    public List<Locker> findAllWithClientInfo() {
        return em.createQuery(
                        "select l from Locker l left join fetch l.client order by l.number",
                        Locker.class)
                .getResultList();
    }

    public void update(Locker locker) {
        em.merge(locker);
    }
}
