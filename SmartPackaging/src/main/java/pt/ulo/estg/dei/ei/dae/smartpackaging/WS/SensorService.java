package pt.ulo.estg.dei.ei.dae.smartpackaging.WS;

import jakarta.ejb.EJB;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.ReadingHistoryDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.ReadingRequestDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.ReadingResponseDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.SensorDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs.MonitoringBean;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs.SensorBean;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.ReadingStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.InvalidValueException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.MandatoryValuesNotPresentException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Exceptions.ReadingTypeMismatchException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;


@Path("/v1/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorService {

    @EJB
    private MonitoringBean monitoringBean;

    @EJB
    private SensorBean sensorBean;

    @GET
    @Path("/{id}")
    public Response getSensor(@PathParam("id") String id)
            throws MyEntityNotFoundException
    {

        try{
            //api recebe um id TEMP-001
            //Serviço manda o ID para o Bean central de orquestração
            //o bean cria os dto's e faz trhow das custom exceptions
            //O service devolve os erros ou sucessos
            SensorDTO sensor_dto = monitoringBean.consultarSensor(id);
            return Response.ok(sensor_dto).build();

        }catch (MyEntityNotFoundException e){
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }


    @GET
    @Path("/{id}/readings")
    public Response retrieveReadings(
            @PathParam("id") String id,
            @QueryParam("from") String from,
            @QueryParam("to") String to,
            @DefaultValue("0") @QueryParam("page") String page,
            @DefaultValue("20") @QueryParam("size") String size
    ) {
        try {

            Instant fromDate = from == null
                    ? null : Instant.parse(from);

            Instant toDate = to == null
                    ? null : Instant.parse(to);

            ReadingHistoryDTO history =
                    monitoringBean.consultarHistorico(
                            id,
                            fromDate,
                            toDate,
                            Integer.parseInt(page),
                            Integer.parseInt(size)
                    );

            return Response.ok(history).build();

        } catch (MyEntityNotFoundException e) {

            return Response.status(404)
                    .entity(e.getMessage())
                    .build();

        } catch (InvalidValueException |
                 DateTimeParseException |
                 NumberFormatException e) {

            return Response.status(400)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("/active")
    public Response gelAllActive(){
        try{

            List<Sensor> sensors = sensorBean.findAllActive();

            return Response.ok(SensorDTO.from(sensors)).build();

        }catch (Exception e){
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }


    @POST
    @Path("/{id}/readings")
    public Response createReading(@PathParam("id") String id, JsonObject body) {
        if (body == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Request body is required")
                    .build();
        }

        try {

            // Validate JSON field types before converting to the request DTO.
            ReadingRequestDTO dto = new ReadingRequestDTO(
                    readNumber(body, "numericValue"),
                    readNumber(body, "latitude"),
                    readNumber(body, "longitude")
            );

            ReadingResponseDTO readingResponseDTO =  monitoringBean.submeterLeitura(id, dto);

            if (readingResponseDTO.getStatus() == ReadingStatus.IGNORED) {
                return Response.ok(readingResponseDTO).build();
            }

            return Response.status(Response.Status.CREATED)
                    .entity(readingResponseDTO)
                    .build();


        }catch (MyEntityNotFoundException e){ // vai se tornar a 404
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        } catch (MandatoryValuesNotPresentException |
                 ReadingTypeMismatchException |
                 InvalidValueException e) {
            return Response.status(422)
                    .entity(e.getMessage())
                    .build();
        }
    }


    private BigDecimal readNumber(JsonObject body, String field)
            throws InvalidValueException {
        JsonValue value = body.get(field);

        if (value == null || value.getValueType() == JsonValue.ValueType.NULL) {
            return null;
        }

        if (value.getValueType() != JsonValue.ValueType.NUMBER) {
            throw new InvalidValueException(field + " must be a number");
        }

        return body.getJsonNumber(field).bigDecimalValue();
    }

}