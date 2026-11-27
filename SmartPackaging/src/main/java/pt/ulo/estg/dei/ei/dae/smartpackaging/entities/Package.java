package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

@Entity
public class Package {

    @Id
    private int id;

    @NotNull
    private int externalID;

    @NotBlank
    private String status;

    @NotBlank
    private String packageType;

    @NotNull
    private Date deliveredAt;

    @ManyToOne
    private Order order;

    @ManyToOne
    private Sensor sensor;

    public Package() {
    }

    public Package(int id, int externalID, String status, String packageType, Date deliveredAt, Order order, Sensor sensor) {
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

    public String getStatus() {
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

    public Sensor getSensor() {
        return sensor;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setExternalID(int externalID) {
        this.externalID = externalID;
    }

    public void setStatus(String status) {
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

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }
}
