package pt.ulo.estg.dei.ei.dae.smartpackaging.Repositories;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Order;

@Stateless
public class OrderRepository {

    @PersistenceContext
    EntityManager entityManager;

    public Order find(int id){
        return entityManager.find(Order.class,id);
    }
}
