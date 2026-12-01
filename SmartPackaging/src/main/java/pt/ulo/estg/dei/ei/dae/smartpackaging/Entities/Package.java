package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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

    @OneToMany(mappedBy = "packages")
    private List<Sensor> sensor = new ArrayList<>();

    @OneToMany(mappedBy = "_package")
    public List<Alert> alert;

    public Package() {
    }

    public Package(int id, int externalID, String status, String packageType, Date deliveredAt, Order order, Sensor sensor) {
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

}
