package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.validation.ConstraintViolationException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Customer;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Order;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Package;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Repositories.OrderRepository;

import java.util.Date;
import java.util.List;

@Stateless
public class OrderBean {

    @EJB
    OrderRepository orderRepository;

    public void create(int id, int externalID, Date registeredAt, Customer customer, List<Package> packages) throws Exception {
        if(orderRepository.find(id) != null){
            throw new Exception("Order already exists");
        }
        try {
            orderRepository.create(id, externalID, registeredAt, customer, packages);
        } catch (ConstraintViolationException e){
            throw new Exception(e);
        }
    }

    public Order find(int id) {
        Order order  = orderRepository.find(id);
        return order;
    }

    public Order findWithPackages(int id){
        Order order = find(id);
        order.getPackages().size();
        return order;
    }
}
