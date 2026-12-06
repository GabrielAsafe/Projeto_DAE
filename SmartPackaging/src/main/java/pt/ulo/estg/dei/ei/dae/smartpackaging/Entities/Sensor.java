package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
public class Sensor {
    @Id
    private String id;

    @NotNull
    @Enumerated(EnumType.STRING)
    private SensorType type;

    @NotNull
    @Enumerated(EnumType.STRING)
    private SensorStatus status;

    @NotNull
    private Date activateAt;

    @NotNull
    private Date deactivatedAt;

    @ManyToOne
    private Package packages;

    @OneToMany(mappedBy = "sensor")
    private List<SensorReading> readings = new ArrayList<>();

    public Sensor() {
    }

    public Sensor(String id, SensorType type, SensorStatus status, Date activateAt, Date deactivatedAt, Package packages) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.activateAt = activateAt;
        this.deactivatedAt = deactivatedAt;
        this.packages = packages;


    }
// ------------------------------------------BUSINESS RULLES -----------------------------------------------


    //se sensor inactive retorna IGNORED 200
    public  boolean isPackageDelivered() {
        return packages.getStatus() == PackageStatus.DELIVERED;
    }

    public boolean isActive(){
        return status == SensorStatus.ACTIVE;
    }









    // --------------------------------------BOILERPLATE GET & SET ------------------------------------------
    public String getId() {
        return id;
    }

    public SensorType getType() {
        return type;
    }

    public SensorStatus getStatus() {
        return status;
    }

    public Date getActivateAt() {
        return activateAt;
    }

    public Date getDeactivatedAt() {
        return deactivatedAt;
    }

    public Package getPackages() {
        return packages;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setType(SensorType type) {
        this.type = type;
    }

    public void setStatus(SensorStatus status) {
        this.status = status;
    }

    public void setActivateAt(Date activateAt) {
        this.activateAt = activateAt;
    }

    public void setDeactivatedAt(Date deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }

    public void setPackages(Package packages) {
        this.packages = packages;
    }

    public List<SensorReading> getReadings() {
        return readings;
    }

    public void setReadings(List<SensorReading> readings) {
        this.readings = readings;
    }

}
