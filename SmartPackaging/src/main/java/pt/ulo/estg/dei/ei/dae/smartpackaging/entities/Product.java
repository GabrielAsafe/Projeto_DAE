package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Product {

    @Id
    private int id;

    @NotNull
    private int sku;

    @NotBlank
    private String name;

    @ManyToMany(mappedBy = "products")
    private List<PackageItem> packageItems = new ArrayList<>();

}
