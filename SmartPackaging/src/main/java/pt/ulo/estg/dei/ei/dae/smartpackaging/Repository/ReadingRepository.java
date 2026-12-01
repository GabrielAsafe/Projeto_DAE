package pt.ulo.estg.dei.ei.dae.smartpackaging.Repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;

import java.util.List;
@Stateless

public class ReadingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(SensorReading reading){
        //se forn necessário joins entram aqui
        entityManager.persist(reading);
        entityManager.flush();
    }

    public SensorReading findLatest(String sensorId) {
        return entityManager.createQuery(
                        "SELECT r FROM SensorReading r " +
                                "WHERE r.sensor.id = :sensorId " +
                                "ORDER BY r.receivedAt DESC",
                        SensorReading.class
                )
                .setParameter("sensorId", sensorId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<SensorReading> findHistory(String sensorId) {
        return entityManager.createQuery(
                        "SELECT r FROM SensorReading r " +
                                "WHERE r.sensor.id = :sensorId " +
                                "ORDER BY r.receivedAt DESC",
                        SensorReading.class
                )
                .setParameter("sensorId", sensorId)
                .getResultList();
    }

}
