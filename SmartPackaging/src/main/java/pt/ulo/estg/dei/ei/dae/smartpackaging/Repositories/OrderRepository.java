package pt.ulo.estg.dei.ei.dae.smartpackaging.Repositories;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Customer;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Order;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Package;

import java.util.Date;
import java.util.List;

@Stateless
public class OrderRepository {

    @PersistenceContext
    EntityManager entityManager;

    public Order find(int id){
        return entityManager.find(Order.class,id);
    }

    public Order create(int id, int externalID, Date registeredAt, Customer customer, List<Package> packages){
        Order order = new Order(id, externalID, registeredAt, customer, packages);
        entityManager.persist(order);
        entityManager.flush();
        return order;
    }
}
