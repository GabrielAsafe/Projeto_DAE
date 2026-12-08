package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "package_items")
public class PackageItem {

    @Id
    private int id;

    @Positive
    private int quantity;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(optional = false)
    @JoinColumn(name = "package_id", nullable = false)
    private Package pack;

    public PackageItem() {
    }

    public PackageItem(int id, int quantity,
                       Product product, Package pack) {
        this.id = id;
        this.quantity = quantity;
        this.product = product;
        this.pack = pack;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Package getPack() {
        return pack;
    }

    public void setPack(Package pack) {
        this.pack = pack;
    }
}