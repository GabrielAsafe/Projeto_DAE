package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.ejb.Stateless;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Order;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Repositories.OrderRepository;

@Stateless
public class OrderBean {

    OrderRepository orderRepository;

    public Order find(int id) {
        Order order  = orderRepository.find(id);
        return order;
    }
}
