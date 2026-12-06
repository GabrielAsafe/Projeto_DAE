package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.*;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Alert;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.*;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Events.EventPublisher;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Events.ImpactDetected;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.InvalidValueException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.MandatoryValuesNotPresentException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.ReadingTypeMismatchException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


/**
 * Consultar sensor
 *
 * Validar leituras
 *
 * Verificar estado e entrega
 *
 * Detetar impactos
 *
 * Converter entidades em DTOs
 */

@Stateless
public class MonitoringBean {

    // Valor provisório (g), configurável por propriedade JVM.
    // Confirmar o limiar de fábrica com o grupo.
    private static final BigDecimal IMPACT_THRESHOLD = new BigDecimal(
            System.getProperty("smartpackaging.impact.threshold.g", "3.0")
    );

    @EJB
    private SensorBean sensorBean;

    @EJB
    private ReadingBean readingBean;

    @EJB
    private AlertBean alertBean;

    @Inject
    private EventPublisher eventPublisher;


    /**
     * EP05 Consultar um sensor
     */
    public SensorDTO consultarSensor(String id) throws MyEntityNotFoundException {

        Sensor sensor = sensorBean.find(id);

        if (sensor == null){
            throw new MyEntityNotFoundException("Sensor not found");
        }

        SensorDTO dto_response = new SensorDTO(
                sensor.getId(),
                sensor.getType(),
                sensor.getStatus(),
                sensor.getActivateAt(),
                sensor.getDeactivatedAt(),
                sensor.getPackages().getId()

                );



        SensorReading reading =  readingBean.findLatest(sensor.getId());

        if (reading != null){
            SensorReadingDTO IG = new SensorReadingDTO(
                    reading.getNumericValue(),
                    reading.getLatitude(),
                    reading.getLongitude(),
                    reading.getId(),
                    sensor.getId(),
                    sensor.getType(),
                    reading.getMeasureType(),
                    reading.getReceivedAt());

            dto_response.setLastReading(IG);
        }


        return dto_response;
    }

    /**
     *EP06
    */

    public ReadingResponseDTO submeterLeitura(String id, ReadingRequestDTO dto)
            throws MandatoryValuesNotPresentException, MyEntityNotFoundException, ReadingTypeMismatchException, InvalidValueException {


        if(dto == null)
            throw new InvalidValueException("Valor Não preenchido");

        Sensor sensor = sensorBean.find(id);

        if (sensor == null){
            throw new MyEntityNotFoundException("Sensor not found");
        }



        //se sensor inactive retorna IGNORED 200  -> regra de negócio na entidade
        if (sensor.isPackageDelivered()) {
            return new ReadingResponseDTO(
                    null, id, null, ReadingStatus.IGNORED,
                    false, null, ReadingIgnoredReason.PACKAGE_DELIVERED
            );
        }

        if (!sensor.isActive()) {
            return new ReadingResponseDTO(
                    null, id, null, ReadingStatus.IGNORED,
                    false, null, ReadingIgnoredReason.SENSOR_INACTIVE
            );
        }

        BigDecimal numericValue = dto.getNumericValue();
        BigDecimal latitude = dto.getLatitude();
        BigDecimal longitude = dto.getLongitude();



        //TODO validar se isso não devia ser validado pela entity
        if (sensor.getType() == SensorType.GPS) {

            if (latitude == null || longitude == null) {
                throw new MandatoryValuesNotPresentException(
                        "GPS coordinates are required"
                );
            }

            if (numericValue != null) {
                throw new ReadingTypeMismatchException(
                        "GPS does not accept numericValue"
                );
            }
            if (latitude.abs().compareTo(BigDecimal.valueOf(90)) > 0 ||
                    longitude.abs().compareTo(BigDecimal.valueOf(180)) > 0) {

                throw new InvalidValueException(
                        "Invalid GPS coordinates"
                );
            }

        } else {

            if (numericValue == null) {
                throw new MandatoryValuesNotPresentException(
                        "Numeric value is required"
                );
            }

            if (latitude != null || longitude != null) {
                throw new ReadingTypeMismatchException(
                        "Sensor does not accept GPS coordinates"
                );
            }


        }

        //receivedAt é gerado pelo servidor


        SensorReading reading = new SensorReading(
                null,
                Instant.now(),
                dto.getNumericValue(),
                dto.getLatitude(),
                dto.getLongitude(),
                sensor
        );

        readingBean.save(reading);

        Long alertId = null;

        // O observador CDI imediato cria o alerta na mesma transação.
        if (reading.isImpact(IMPACT_THRESHOLD)) {
            eventPublisher.publish(new ImpactDetected(reading.getId()));

            Alert alert = alertBean.findByReading(reading.getId());
            if (alert == null || alert.getId() == null) {
                throw new IllegalStateException("Impact alert was not created");
            }
            alertId = alert.getId();
        }

        return new ReadingResponseDTO(
                reading.getId(), sensor.getId(), reading.getReceivedAt(),
                ReadingStatus.RECORDED, alertId != null, alertId, null
        );

    }


    /**
     *EP07
     */
    public ReadingHistoryDTO consultarHistorico(String id, Instant from, Instant to, int page, int size) throws MyEntityNotFoundException, InvalidValueException {

        Sensor sensor = sensorBean.find(id);

        if (sensor == null)
            throw new MyEntityNotFoundException("Sensor not found");

        // toDO confirmar que essa regra de negócio fica aqui mas quase certeza que vai ter de sair
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidValueException(
                    "Invalid pagination parameters"
            );
        }
        if ((long) page * size > Integer.MAX_VALUE) {
            throw new InvalidValueException("Page is too large");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidValueException("Invalid date interval");
        }


        List<SensorReading> lista = readingBean.findHistory(sensor.getId(),from,to,page,size);
        List<SensorReadingDTO> dto_response = new ArrayList<>();

        for (SensorReading elemento: lista){
            dto_response.add(new SensorReadingDTO(
                    elemento.getNumericValue(),
                    elemento.getLatitude(),
                    elemento.getLongitude(),
                    elemento.getId(),
                    elemento.getSensor().getId(),
                    elemento.getSensor().getType(),
                    elemento.getMeasureType(),
                    elemento.getReceivedAt()
                    ));
        }


        long total = readingBean.countHistory(sensor.getId(), from,to);

        return new ReadingHistoryDTO(sensor.getId(), page,size,total,dto_response);

    }

}
