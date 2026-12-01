package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;


import java.util.Date;

/**
 * EP05 Consultar um sensor
 */
public class SensorDTO {

    private String id;
    private String type;
    private String status;
    private Date activatedAt;
    private Date deactivatedAt;
    private int packageId = 0;
    private SensorReadingDTO lastReading;

    public SensorDTO(){}
    public SensorDTO(String id, String type, String status, Date activateAt, Date deactivatedAt) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.activatedAt = activateAt;
        this.deactivatedAt = deactivatedAt;

    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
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
