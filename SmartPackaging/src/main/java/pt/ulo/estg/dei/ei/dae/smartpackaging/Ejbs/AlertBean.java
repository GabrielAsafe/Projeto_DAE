package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.ejb.Stateless;
import jakarta.enterprise.event.Observes;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Alert;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.AlertType;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Events.ImpactDetected;

import java.time.Instant;

@Stateless
public class AlertBean {
    @PersistenceContext
    private EntityManager entityManager;


    /**
     * Observador CDI do impacto: executado automaticamente após fire().
     * Recupera a leitura de origem e cria um alerta IMPACT ligado à leitura
     * e ao volume. Na configuração transacional EJB habitual (REQUIRED),
     * participa na transação do processamento quando esta existe.
     * O EP06 consulta o alerta pela leitura após a publicação síncrona.
     */

    public void onImpactDetected(
            @Observes ImpactDetected event
    ) {

        SensorReading reading = entityManager.find(
                SensorReading.class,
                event.getReadingId()
        );

        if (reading == null) {
            throw new IllegalStateException("Reading not found for impact event");
        }

        Alert alert = new Alert(
                null,
                AlertType.IMPACT,
                Instant.now(),
                "Impact detected",
                reading.getSensor().getPackages(),
                reading
        );

        save(alert);
    }

    public void save(Alert alert){
        //se forn necessário joins entram aqui
        entityManager.persist(alert);
        entityManager.flush();
    }

    public Alert findByReading(Long readingId) {
        return entityManager.createNamedQuery("findImpactAlertByReading", Alert.class)
                .setParameter("readingId", readingId)
                .setParameter("type", AlertType.IMPACT)
                .getResultStream()
                .findFirst()
                .orElse(null);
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
