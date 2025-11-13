package ru.skillbox.skillfitbox.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.skillbox.skillfitbox.entity.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TrainerRepository {
    @PersistenceContext
    private EntityManager em;

    public Trainer save(Trainer trainer) {
        if (trainer.getId() == null) {
            em.persist(trainer);
            return trainer;
        } else {
            return em.merge(trainer);
        }
    }

    public Trainer update(Trainer trainer) {
        return em.merge(trainer);
    }

    public Trainer findById(UUID id) {
        return em.find(Trainer.class, id);
    }

    public List<Trainer> findAll() {
        return em.createQuery("select t from Trainer t order by t.createdDatetime desc", Trainer.class)
                .getResultList();
    }

    public Trainer findTrainerDetailById(UUID id) {
        List<Trainer> result = em.createQuery(
                        "select t from Trainer t left join fetch t.clients where t.id = :id",
                        Trainer.class)
                .setParameter("id", id)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }
}
