package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;

import java.util.List;

public class ReadingHistoryDTO {
    String sensorId;
    int page;
    int size;
    long total;
    List<SensorReadingDTO> readings;


    public ReadingHistoryDTO(){}
    public ReadingHistoryDTO(String sensorId, int page, int size, long total, List<SensorReadingDTO> readings) {
        this.sensorId = sensorId;
        this.page = page;
        this.size = size;
        this.total = total;
        this.readings = readings;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<SensorReadingDTO> getReadings() {
        return readings;
    }

    public void setReadings(List<SensorReadingDTO> readings) {
        this.readings = readings;
    }
}
