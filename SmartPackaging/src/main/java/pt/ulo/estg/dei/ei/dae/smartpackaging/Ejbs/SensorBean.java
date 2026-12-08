package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.PackageStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorStatus;

import java.util.List;

@Stateless
public class SensorBean {
    @PersistenceContext
    private EntityManager entityManager;

    public Sensor find(String id){
        //em um rich domain model o bean tem responsabilidades de:
        //Coordenação;Transações;Persistência
        //isso faz com que a entidade tenha regras de negócio como garantir que
        //um sensor pertence apenas a um pacote...
        return entityManager.find(Sensor.class,id);
    }

    public List<Sensor> findAllActive() {
        return entityManager.createNamedQuery(
                        "Sensor.findAllActive", Sensor.class
                )
                .setParameter("sensorStatus", SensorStatus.ACTIVE)
                .setParameter("packageStatus", PackageStatus.DELIVERED)
                .getResultList();
    }
}
