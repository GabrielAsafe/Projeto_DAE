package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;

import java.time.Instant;
import java.util.List;

@Stateless
public class ReadingBean {
    @PersistenceContext
    private EntityManager entityManager;

    public void save(SensorReading reading){


        entityManager.persist(reading);
        entityManager.flush();
    }

    public SensorReading findLatest(String sensorId) {
        return entityManager.createQuery(
                        "SELECT r FROM SensorReading r " +
                                "WHERE r.sensor.id = :sensorId " +
                                "ORDER BY r.receivedAt DESC, r.id DESC",
                        SensorReading.class
                )
                .setParameter("sensorId", sensorId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<SensorReading> findHistory(
            String sensorId,
            Instant from,
            Instant to,
            int page,
            int size
    ) {
        return entityManager.createNamedQuery(
                        "getReadingHistory",
                        SensorReading.class
                )
                .setParameter("sensorId", sensorId)
                .setParameter("from", from)
                .setParameter("to", to)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    public long countHistory(
            String sensorId,
            Instant from,
            Instant to
    ) {
        return entityManager.createNamedQuery(
                        "countReadingHistory", Long.class)
                .setParameter("sensorId", sensorId)
                .setParameter("from", from)
                .setParameter("to", to)
                .getSingleResult();
    }

}
