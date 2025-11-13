package ru.skillbox.skillfitbox.repository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import ru.skillbox.skillfitbox.entity.Client;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;

@Repository
@Slf4j
@RequiredArgsConstructor
public class ClientRepository {
    @PersistenceContext
    private EntityManager em;

    public Client save(Client client) {
        em.persist(client);
        return client;
    }

    public Client update(Client client) {
        return em.merge(client);
    }

    public Client findById(UUID id) {
        return em.find(Client.class, id);
    }

    public List<Client> findAll() {
        return em.createQuery("select c from Client c order by c.createdDatetime desc", Client.class)
                .getResultList();
    }

    public Client findClientDetailById(UUID id) {
        List<Client> result = em.createQuery(
                        "select distinct c from Client c " +
                                "left join fetch c.trainer " +
                                "left join fetch c.locker " +
                                "left join fetch c.services s " +
                                "where c.id = :id",
                        Client.class)
                .setParameter("id", id)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }
}

