package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="products")
public class Product {

    @Id
    private int id;

    @NotNull
    private int sku;

    @NotBlank
    private String name;

    @ManyToMany(mappedBy = "products")
    private List<PackageItem> packageItems = new ArrayList<>();

    public Product() {
    }

    public Product(int id, int sku, String name, List<PackageItem> packageItems) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.packageItems = packageItems;
    }

    public int getId() {
        return id;
    }

    public int getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public List<PackageItem> getPackageItems() {
        return packageItems;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSku(int sku) {
        this.sku = sku;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPackageItems(List<PackageItem> packageItems) {
        this.packageItems = packageItems;
    }
}
