package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.MeasureType;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorType;

import java.math.BigDecimal;
import java.time.Instant;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;
import java.util.List;
import java.util.stream.Collectors;
@Entity
@Table(name = "sensor_readings")
@NamedQueries({
        @NamedQuery(
                name = "getReadingHistory",
                query = "SELECT r FROM SensorReading r " +
                        "WHERE r.sensor.id = :sensorId " +
                        "AND r.receivedAt >= COALESCE(:from, r.receivedAt) " +
                        "AND r.receivedAt <= COALESCE(:to, r.receivedAt) " +
                        "ORDER BY r.receivedAt DESC, r.id DESC"
        ),
        @NamedQuery(
                name = "countReadingHistory",
                query = "SELECT COUNT(r) FROM SensorReading r " +
                        "WHERE r.sensor.id = :sensorId " +
                        "AND r.receivedAt >= COALESCE(:from, r.receivedAt) " + //O PostgreSQL não consegue determinar o tipo de dados do parâmetro utilizado isoladamente no IS NULL.
                        "AND r.receivedAt <= COALESCE(:to, r.receivedAt)"       //coalesce devolve o primeiro valor que não seja null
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

    @Column(precision = 15, scale = 6)
    private BigDecimal numericValue;

    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;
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
