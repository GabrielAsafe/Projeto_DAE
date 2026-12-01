package pt.ulo.estg.dei.ei.dae.smartpackaging.Repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Alert;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;

@Stateless
public class AlertRepository {
    @PersistenceContext
    private EntityManager entityManager;

    public void save(Alert alert){
        //se forn necessário joins entram aqui
        entityManager.persist(alert);
        entityManager.flush();
    }

// de nada, pessoa 3
//    public List<Alert> findByPackage(Long packageId) {
//        return entityManager.createQuery(
//                        "SELECT a FROM Alert a " +
//                                "WHERE a.pack.id = :packageId",
//                        Alert.class
//                )
//                .setParameter("packageId", packageId)
//                .getResultList();
//    }

}
