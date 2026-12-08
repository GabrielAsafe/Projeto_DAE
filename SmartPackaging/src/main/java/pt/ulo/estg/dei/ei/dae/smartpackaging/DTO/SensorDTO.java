package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;


import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorType;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;
import jakarta.json.bind.annotation.JsonbNillable;
/**
 * EP05 Consultar um sensor
 */
@JsonbNillable
public class SensorDTO {

    private String id;
    private SensorType type;
    private SensorStatus status;
    private Instant activatedAt;
    private Instant deactivatedAt;
    private int packageId ;
    private SensorReadingDTO lastReading;

    public SensorDTO(){}

    public SensorDTO(String id, SensorType type, SensorStatus status, Instant activateAt, Instant deactivatedAt, int packageId) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.activatedAt = activateAt;
        this.deactivatedAt = deactivatedAt;
        this.packageId = packageId;
    }

    public static SensorDTO from(Sensor sensor) {
        return new SensorDTO(
                sensor.getId(),
                sensor.getType(),
                sensor.getStatus(),
                sensor.getActivateAt(),
                sensor.getDeactivatedAt(),
                sensor.getPackages().getId()
        );
    }

    public static List<SensorDTO> from(List<Sensor> sensors) {
        return sensors.stream()
                .map(SensorDTO::from)
                .collect(Collectors.toList());
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SensorType getType() {
        return type;
    }

    public void setType(SensorType type) {
        this.type = type;
    }

    public SensorStatus getStatus() {
        return status;
    }

    public void setStatus(SensorStatus status) {
        this.status = status;
    }

    public Instant getActivatedAt() {
        return activatedAt;
    }

    public void setActivatedAt(Instant activatedAt) {
        this.activatedAt = activatedAt;
    }

    public Instant getDeactivatedAt() {
        return deactivatedAt;
    }

    public void setDeactivatedAt(Instant deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }

    public int getPackageId() {return packageId;  }

    public void setPackageId(int packageId) {     this.packageId = packageId;    }

    public SensorReadingDTO getLastReading() {        return lastReading;    }

    public void setLastReading(SensorReadingDTO lastReading) {        this.lastReading = lastReading;    }
}
