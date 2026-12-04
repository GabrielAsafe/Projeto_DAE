package pt.ulo.estg.dei.ei.dae.smartpackaging.WS;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs.OrderBean;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Order;

import java.util.List;

@Path("orders")
@Consumes({MediaType.APPLICATION_JSON})
@Produces({MediaType.APPLICATION_JSON})
public class OrderService {

    @EJB
    OrderBean orderBean;

    @GET
    @Path("/{id}")
    public Order getOrderByID(@PathParam("id") int id){
        Order order = orderBean.findWithPackages(id);
        return order;
    }
}
