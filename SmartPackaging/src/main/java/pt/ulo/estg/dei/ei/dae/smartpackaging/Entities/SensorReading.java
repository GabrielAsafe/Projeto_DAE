package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.MeasureType;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "getReadingHistory",
                query = "SELECT r FROM SensorReading r " +
                        "WHERE r.sensor.id = :sensorId " +
                        "AND (:from IS NULL OR r.receivedAt >= :from) " +
                        "AND (:to IS NULL OR r.receivedAt <= :to) " +
                        "ORDER BY r.receivedAt DESC, r.id DESC"
        ),
        @NamedQuery(
                name = "countReadingHistory",
                query = "SELECT COUNT(r) FROM SensorReading r " +
                        "WHERE r.sensor.id = :sensorId " +
                        "AND (:from IS NULL OR r.receivedAt >= :from) " +
                        "AND (:to IS NULL OR r.receivedAt <= :to)"
        )
})
public class SensorReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @NotNull
    @Column(nullable = false)
    private Instant receivedAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "sensor_id", nullable = false)
    private Sensor sensor;

    BigDecimal numericValue ;
    BigDecimal latitude;
    BigDecimal longitude;
    @Enumerated(EnumType.STRING)
    MeasureType measureType;


    public SensorReading(){}
    public SensorReading(Long id, Instant receivedAt, BigDecimal numericValue, BigDecimal latitude, BigDecimal longitude, Sensor sensor) {
        this.id = id;
        this.sensor = sensor;
        this.numericValue = numericValue;
        this.latitude = latitude;
        this.longitude = longitude;
        this.receivedAt = receivedAt;

        defineMeasureType();
    }


        private void defineMeasureType() {

            switch (sensor.getType()) {

                case ACCELERATION:
                    this.measureType = MeasureType.G;
                    break;

                case TEMPERATURE:
                    this.measureType = MeasureType.CELSIUS;
                    break;

                case PRESSURE:
                    this.measureType = MeasureType.HPA;
                    break;

                case GPS:
                    this.measureType = MeasureType.DEGREES;
                    break;
            }
        }


    // ------------------------------------------BUSINESS RULLES -----------------------------------------------

    //o sensor que é responsável por detectar o impácto

    public boolean isImpact(BigDecimal threshold) {

        return sensor.getType() == SensorType.ACCELERATION
                && numericValue != null
                && numericValue.compareTo(threshold) > 0;
    }


    // --------------------------------------BOILERPLATE GET & SET ------------------------------------------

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

    public MeasureType getMeasureType() {
        return measureType;
    }

}
