package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Entity
@Table(name = "customers",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "email")
        }
)
public class Customer {

    @Id
    private int id;

    @NotBlank
    private String name;

    @NotBlank
    private String email;

    @OneToMany
    @NotNull
    protected List<Order> orders;
}
