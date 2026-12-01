package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
public class Sensor {
    @Id
    private String id;

    @NotBlank
    private String type;

    @NotBlank
    private String status;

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

    public Sensor(String id, String type, String status, Date activateAt, Date deactivatedAt, List<Package> packages) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.activateAt = activateAt;
        this.deactivatedAt = deactivatedAt;
        this.packages = packages;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public Date getActivateAt() {
        return activateAt;
    }

    public Date getDeactivatedAt() {
        return deactivatedAt;
    }

    public List<Package> getPackages() {
        return packages;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setActivateAt(Date activateAt) {
        this.activateAt = activateAt;
    }

    public void setDeactivatedAt(Date deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }

    public void setPackages(List<Package> packages) {
        this.packages = packages;
    }

    public List<SensorReading> getReadings() {
        return readings;
    }

    public void setReadings(List<SensorReading> readings) {
        this.readings = readings;
    }
}
