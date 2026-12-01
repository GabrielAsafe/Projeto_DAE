package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.MeasureType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class SensorReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Instant receivedAt;
    BigDecimal numericValue ;
    BigDecimal latitude;
    BigDecimal longitude;
    @Enumerated(EnumType.STRING)
    MeasureType unit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sensor_id")
    public Sensor sensor;

    public SensorReading(){}
    public SensorReading(Long id, Instant receivedAt, BigDecimal numericValue, BigDecimal latitude, BigDecimal longitude, Sensor sensor, MeasureType type) {
        this.id = id;
        this.sensor = sensor;
        this.numericValue = numericValue;
        this.latitude = latitude;
        this.longitude = longitude;
        this.unit = type;
        this.receivedAt = receivedAt;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public BigDecimal getNumericValue() {
        return numericValue;
    }

    public void setNumericValue(BigDecimal numericValue) {
        this.numericValue = numericValue;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public Sensor getSensor() {
        return sensor;
    }

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }

    public MeasureType getUnit() {
        return unit;
    }

    public void setUnit(MeasureType type) {
        this.unit = type;
    }
}
