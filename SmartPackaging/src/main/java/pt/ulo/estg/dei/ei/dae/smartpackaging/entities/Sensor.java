package pt.ulo.estg.dei.ei.dae.smartpackaging.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
public class Sensor {
    @Id
    private String id;

    @NotBlank
    private String type;

    @NotBlank
    private String status;

    @NotNull
    private Date activateAt;

    @NotNull
    private Date deactivatedAt;

    @OneToMany(mappedBy = "sensor")
    private List<Package> packages = new ArrayList<>();



}
