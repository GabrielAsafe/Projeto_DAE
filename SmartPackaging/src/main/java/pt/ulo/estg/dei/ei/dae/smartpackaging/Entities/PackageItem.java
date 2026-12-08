package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="package_items")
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

    public PackageItem() {
    }

    public PackageItem(int id, int quantity, List<Product> products) {
        this.id = id;
        this.quantity = quantity;
        this.products = products;
    }

    public int getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
