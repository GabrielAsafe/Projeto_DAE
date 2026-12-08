package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;

import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.MeasureType;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorType;

import java.math.BigDecimal;
import java.time.Instant;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;
import java.util.List;
import java.util.stream.Collectors;
public class SensorReadingDTO extends ReadingRequestDTO {

    private Long id;
    private String sensorId;
    private SensorType type;
    private MeasureType unit;
    private Instant receivedAt;

    public SensorReadingDTO(){super();}
    public SensorReadingDTO(BigDecimal numericValue, BigDecimal latitude, BigDecimal longitude, Long id, String sensorId, SensorType type, MeasureType unit, Instant receivedAt) {
        super(numericValue, latitude, longitude);
        this.id = id;
        this.sensorId = sensorId;
        this.type = type;
        this.unit = unit;
        this.receivedAt = receivedAt;
    }





//-----------------------------------------boierplate


    // Converts an entity into a DTO
    public static SensorReadingDTO from(SensorReading reading) {
        return new SensorReadingDTO(
                reading.getNumericValue(),
                reading.getLatitude(),
                reading.getLongitude(),
                reading.getId(),
                reading.getSensor().getId(),
                reading.getSensor().getType(),
                reading.getMeasureType(),
                reading.getReceivedAt()
        );
    }

    // Converts a list of entities into a list of DTOs
    public static List<SensorReadingDTO> from(List<SensorReading> readings) {
        return readings.stream()
                .map(SensorReadingDTO::from)
                .collect(Collectors.toList());
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public SensorType getType() {
        return type;
    }

    public void setType(SensorType type) {
        this.type = type;
    }

    public MeasureType getUnit() {
        return unit;
    }

    public void setUnit(MeasureType unit) {
        this.unit = unit;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }
}
