package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.PackageStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.PackageType;

import java.util.Date;

@Entity
public class Package {

    @Id
    private int id;

    @NotNull
    private int externalID;

    @NotBlank
    private PackageStatus status;

    @NotBlank
    private PackageType packageType;

    @NotNull
    private Date deliveredAt;

    @ManyToOne
    private Order order;

    @ManyToOne
    private Sensor sensor;

    public Package() {
    }

    public Package(int id, int externalID, PackageStatus status, PackageType packageType, Date deliveredAt, Order order, Sensor sensor) {
        this.id = id;
        this.externalID = externalID;
        this.status = status;
        this.packageType = packageType;
        this.deliveredAt = deliveredAt;
        this.order = order;
        this.sensor = sensor;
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

    public PackageType getPackageType() {
        return packageType;
    }

    public Date getDeliveredAt() {
        return deliveredAt;
    }

    public Order getOrder() {
        return order;
    }

    public Sensor getSensor() {
        return sensor;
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

    public void setPackageType(PackageType packageType) {
        this.packageType = packageType;
    }

    public void setDeliveredAt(Date deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }
}
