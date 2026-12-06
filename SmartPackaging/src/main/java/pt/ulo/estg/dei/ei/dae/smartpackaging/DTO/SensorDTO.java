package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;


import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorType;

import java.util.Date;

/**
 * EP05 Consultar um sensor
 */
public class SensorDTO {

    private String id;
    private SensorType type;
    private SensorStatus status;
    private Date activatedAt;
    private Date deactivatedAt;
    private int packageId ;
    private SensorReadingDTO lastReading;

    public SensorDTO(){}
    public SensorDTO(String id, SensorType type, SensorStatus status, Date activateAt, Date deactivatedAt, int packageId) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.activatedAt = activateAt;
        this.deactivatedAt = deactivatedAt;
        this.packageId = packageId;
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

    public Date getActivatedAt() {
        return activatedAt;
    }

    public void setActivatedAt(Date activatedAt) {
        this.activatedAt = activatedAt;
    }

    public Date getDeactivatedAt() {
        return deactivatedAt;
    }

    public void setDeactivatedAt(Date deactivatedAt) {
        this.deactivatedAt = deactivatedAt;
    }

    public int getPackageId() {return packageId;  }

    public void setPackageId(int packageId) {     this.packageId = packageId;    }

    public SensorReadingDTO getLastReading() {        return lastReading;    }

    public void setLastReading(SensorReadingDTO lastReading) {        this.lastReading = lastReading;    }
}
