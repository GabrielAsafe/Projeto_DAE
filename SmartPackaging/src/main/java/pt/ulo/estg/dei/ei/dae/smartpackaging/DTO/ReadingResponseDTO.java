package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;
import jakarta.json.bind.annotation.JsonbProperty;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.ReadingIgnoredReason;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.ReadingStatus;

import java.time.Instant;
import jakarta.json.bind.annotation.JsonbNillable;
public class ReadingResponseDTO {

    private Long readingId;
    private String sensorId;
    private Instant receivedAt;
    private ReadingStatus status;
    private boolean alertGenerated;
    private Long alertId;
    private ReadingIgnoredReason reason;

    public ReadingResponseDTO(){}
    public ReadingResponseDTO(Long readingId, String sensorId, Instant receivedAt, ReadingStatus status, boolean alertGenerated, Long alert, ReadingIgnoredReason reason) {
        this.readingId = readingId;
        this.sensorId = sensorId;
        this.receivedAt = receivedAt;
        this.status = status;
        this.alertGenerated = alertGenerated;
        this.alertId = alert;
        this.reason = reason;
    }


    @JsonbNillable
    public Long getReadingId() {
        return readingId;
    }

    @JsonbNillable
    public Long getAlertId() {
        return alertId;
    }

    public void setReadingId(Long readingId) {
        this.readingId = readingId;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public ReadingStatus getStatus() {
        return status;
    }

    public void setStatus(ReadingStatus status) {
        this.status = status;
    }

    public boolean isAlertGenerated() {
        return alertGenerated;
    }

    public void setAlertGenerated(boolean alertGenerated) {
        this.alertGenerated = alertGenerated;
    }

    public void setAlertId(Long alertId) {
        this.alertId = alertId;
    }

    public ReadingIgnoredReason getReason() {
        return reason;
    }

    public void setReason(ReadingIgnoredReason reason) {
        this.reason = reason;
    }
}
