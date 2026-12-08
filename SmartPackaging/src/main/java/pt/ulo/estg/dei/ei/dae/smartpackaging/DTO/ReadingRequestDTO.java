package pt.ulo.estg.dei.ei.dae.smartpackaging.DTO;

import java.math.BigDecimal;

/**
 * EP06 Submeter leitura do sensor
 */
public class ReadingRequestDTO {

    BigDecimal numericValue ;
    BigDecimal latitude;
    BigDecimal longitude;

    public ReadingRequestDTO(){}

    public ReadingRequestDTO(BigDecimal numericValue, BigDecimal latitude, BigDecimal longitude) {
        this.numericValue = numericValue;
        this.latitude = latitude;
        this.longitude = longitude;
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
}
