package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

@Entity
public class Package {

    @Id
    private int id;

    @NotNull
    private int externalID;

    @NotBlank
    private String status;

    @NotBlank
    private String packageType;

    @NotNull
    private Date deliveredAt;

    @ManyToOne
    private Order order;

    @ManyToOne
    private Sensor sensor;

}
