package ru.skillbox.skillfitbox.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.skillbox.skillfitbox.entity.AdditionalService;
import ru.skillbox.skillfitbox.entity.Client;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AdditionalServiceRepository {
    @PersistenceContext
    private EntityManager em;

    public AdditionalService findById(String id) {
        return em.find(AdditionalService.class, id);
    }

    public List<AdditionalService> findAllWithDetails() {
        return em.createQuery(
                        "select distinct s from AdditionalService s left join fetch s.clients c order by s.name",
                        AdditionalService.class)
                .getResultList();
    }

    public void addServiceToClient(UUID clientId, String serviceId) {
        Client client = em.find(Client.class, clientId);
        AdditionalService service = em.find(AdditionalService.class, serviceId);
        if (client == null || service == null) {
            throw new IllegalArgumentException("Client or Service not found");
        }
        if (client.getServices() == null) {
            client.setServices(new java.util.ArrayList<>());
        }
        client.getServices().add(service);
        em.merge(client);
    }

    public AdditionalService findDetailsById(String id) {
        List<AdditionalService> result = em.createQuery(
                        "select s from AdditionalService s left join fetch s.clients where s.id = :id",
                        AdditionalService.class)
                .setParameter("id", id)
                .getResultList();
        return result.isEmpty() ? null : result.get(0);
    }
}
