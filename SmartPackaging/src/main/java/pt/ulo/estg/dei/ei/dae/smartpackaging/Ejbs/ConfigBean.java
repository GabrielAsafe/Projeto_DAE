package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.util.Date;
import java.util.logging.Logger;

@Singleton
@Startup
public class ConfigBean {

    @EJB
    OrderBean orderBean;

    @PostConstruct
    public void init() {
        try {
            orderBean.create(1,1, new Date(), null, null);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
