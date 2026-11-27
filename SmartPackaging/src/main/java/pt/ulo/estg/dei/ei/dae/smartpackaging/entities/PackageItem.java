package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
public class PackageItem {

    @Id
    private int id;

    @NotNull
    private int quantity;

    @ManyToMany
    @JoinTable(
            name="packageitem_product",
            joinColumns = @JoinColumn(
                    name="packageitem_id",
                    referencedColumnName = "id"
            ),
            inverseJoinColumns = @JoinColumn(
                    name="product_id",
                    referencedColumnName = "id"
            )
    )
    private List<Product> products = new ArrayList<>();

}
