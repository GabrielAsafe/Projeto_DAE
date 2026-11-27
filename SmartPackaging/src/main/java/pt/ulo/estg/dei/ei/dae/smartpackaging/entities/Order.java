package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
public class Order {

    @Id
    private int id;

    @NotNull
    private int externalID;

    @NotNull
    private Date registeredAt;

    @ManyToOne
    @NotNull
    protected Customer customer;

    @OneToMany(mappedBy = "order")
    private List<Package> packages = new ArrayList<>();

    public Order() {
    }

    public Order(int id, int externalID, Date registeredAt, Customer customer, List<Package> packages) {
        this.id = id;
        this.externalID = externalID;
        this.registeredAt = registeredAt;
        this.customer = customer;
        this.packages = packages;
    }

    public int getId() {
        return id;
    }

    public int getExternalID() {
        return externalID;
    }

    public Date getRegisteredAt() {
        return registeredAt;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<Package> getPackages() {
        return packages;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setExternalID(int externalID) {
        this.externalID = externalID;
    }

    public void setRegisteredAt(Date registeredAt) {
        this.registeredAt = registeredAt;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setPackages(List<Package> packages) {
        this.packages = packages;
    }
}
