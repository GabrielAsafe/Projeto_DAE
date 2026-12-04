package pt.ulo.estg.dei.ei.dae.smartpackaging.Entities;

import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.Roles;

public class Logistic extends User {

    @Override
    public Roles role() {
        return Roles.LOGISTICS;
    }

    public Logistic() {
    }

    public Logistic(int id, String password, String name, String email) {
        super(id, password, name, email);
    }
}
