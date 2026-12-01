package pt.ulo.estg.dei.ei.dae.smartpackaging.Repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;

@Stateless
public class SensorRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Sensor find(String id){
        //não tem throw de nada pois quem trata da lógica de negócio não é o repo
        return entityManager.find(Sensor.class,id);
    }

}
