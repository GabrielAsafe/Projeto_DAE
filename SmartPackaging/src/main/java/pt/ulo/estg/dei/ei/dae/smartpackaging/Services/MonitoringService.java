package pt.ulo.estg.dei.ei.dae.smartpackaging.Services;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.SensorDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.SensorReadingDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.SensorReading;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Repository.ReadingRepository;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Repository.SensorRepository;

@Stateless
public class MonitoringService {

    @EJB
    private SensorRepository sensorRepository;

    @EJB
    private ReadingRepository readingRepository;




    /**
     * EP05 Consultar um sensor
     */
    public SensorDTO consultarSensor(String id) throws MyEntityNotFoundException {

        Sensor sensor = sensorRepository.find(id);

        if (sensor == null){
            throw new MyEntityNotFoundException("Sensor not found");
        }

        SensorDTO response = new SensorDTO(
                sensor.getId(),
                sensor.getType(),
                sensor.getStatus(),
                sensor.getActivateAt(),
                sensor.getDeactivatedAt()
                );


        SensorReading reading =  readingRepository.findLatest(sensor.getId());

        if (reading != null){
            SensorReadingDTO IG = new SensorReadingDTO(
                    reading.getNumericValue(),
                    reading.getLatitude(),
                    reading.getLongitude(),
                    reading.getId(),
                    sensor.getId(),
                    sensor.getType(),
                    reading.getUnit(),
                    reading.getReceivedAt());

            response.setLastReading(IG);
        }


        return response;
    }
}
