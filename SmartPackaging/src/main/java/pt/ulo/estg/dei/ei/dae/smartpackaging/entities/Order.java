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
}
