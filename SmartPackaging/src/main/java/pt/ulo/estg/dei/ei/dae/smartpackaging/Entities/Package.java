package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.PackageStatus;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "packages")
public class Package {

    @Id
    private int id;

    @NotNull
    @Column(name = "external_id")
    private int externalID;

    @NotNull
    @Enumerated(EnumType.STRING)
    private PackageStatus status;

    @NotBlank
    @Column(name = "package_type")
    private String packageType;


    @Column(name = "delivered_at")
    private Date deliveredAt;

    @ManyToOne
    private Order order;

    @OneToMany(mappedBy = "packages")
    private List<Sensor> sensor = new ArrayList<>();

    @OneToMany(mappedBy = "_package")
    public List<Alert> alert;

    @OneToMany(mappedBy = "pack")
    private List<PackageItem> items = new ArrayList<>();

    public Package() {
    }

    public Package(int id, int externalID, PackageStatus status, String packageType, Date deliveredAt, Order order, Sensor sensor) {
        this.id = id;
        this.externalID = externalID;
        this.status = status;
        this.packageType = packageType;
        this.deliveredAt = deliveredAt;
        this.order = order;
    }

    public int getId() {
        return id;
    }

    public int getExternalID() {
        return externalID;
    }

    public PackageStatus getStatus() {
        return status;
    }

    public String getPackageType() {
        return packageType;
    }

    public Date getDeliveredAt() {
        return deliveredAt;
    }

    public Order getOrder() {
        return order;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void setExternalID(int externalID) {
        this.externalID = externalID;
    }

    public void setStatus(PackageStatus status) {
        this.status = status;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public void setDeliveredAt(Date deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public List<Sensor> getSensor() {
        return sensor;
    }

    public void setSensor(List<Sensor> sensor) {
        this.sensor = sensor;
    }

    public List<Alert> getAlert() {
        return alert;
    }

    public void setAlert(List<Alert> alert) {
        this.alert = alert;
    }

    public List<PackageItem> getItems() {
        return items;
    }

    public void setItems(List<PackageItem> items) {
        this.items = items;
    }
}
