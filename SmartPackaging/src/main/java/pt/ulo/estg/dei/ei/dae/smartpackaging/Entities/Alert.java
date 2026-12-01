package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.AlertType;

import java.time.Instant;


@Entity
public class Alert {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id ;
    @NotNull
    @Enumerated(EnumType.STRING)
    AlertType type ;
    @NotNull
    Instant createdAt ;
    String description;

    @ManyToOne
    public Package _package;


    public Alert(){}
    public Alert(Long id, AlertType type, Instant createdAt, String description, Package _package) {
        this.id = id;
        this.type = type;
        this.createdAt = createdAt;
        this.description = description;
        this._package = _package;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AlertType getType() {
        return type;
    }

    public void setType(AlertType type) {
        this.type = type;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Package get_package() {
        return _package;
    }

    public void set_package(Package _package) {
        this._package = _package;
    }
}
