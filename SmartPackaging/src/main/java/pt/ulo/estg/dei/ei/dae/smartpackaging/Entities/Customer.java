package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.Roles;

import java.util.List;

@Entity
public class Customer extends User{

    @OneToMany
    @NotNull
    protected List<Order> orders;

    @Override
    public Roles role() {
        return Roles.CUSTOMER;
    }

    public Customer() {
    }

    public Customer(int id, String password, String name, String email, List<Order> orders) {
        super(id, password, name, email);
        this.orders = orders;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
