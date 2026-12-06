package pt.ulo.estg.dei.ei.dae.smartpackaging.Ejbs;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Customer;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Order;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Package;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Entities.Sensor;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.PackageStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.PackageType;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorStatus;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Enums.SensorType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Logger;

/** Dados de desenvolvimento. Remover ou desativar antes de producao. */
@Singleton
@Startup
public class ConfigBean {
    @PersistenceContext
    private EntityManager entityManager;

    private static final Logger logger = Logger.getLogger(ConfigBean.class.getName());

    @PostConstruct
    public void init() {
        Date now = new Date();
        Instant activatedAt = new Date(now.getTime() - 3600000L).toInstant();

        Customer customer = entityManager.find(Customer.class, 9001);
        if (customer == null) {
            customer = new Customer(9001, "Cliente de Teste",
                    "cliente-teste@example.test", new ArrayList<Order>());
            entityManager.persist(customer);
        }

        Order order = entityManager.find(Order.class, 9501);
        if (order == null) {
            order = new Order(9501, 9501, Date.from(activatedAt), customer,
                    new ArrayList<Package>());
            entityManager.persist(order);
            // Customer.orders is currently a separate owning association.
            customer.getOrders().add(order);
        }

        Package inTransit = createPackage(9101, PackageStatus.IN_TRANSIT,
                PackageType.ISOTHERMAL, null, order);
        Package delivered = createPackage(9102, PackageStatus.DELIVERED,
                PackageType.ORIGINAL, now, order);

        createSensor("TEMP-001", SensorType.TEMPERATURE, SensorStatus.ACTIVE,
                activatedAt, null, inTransit);
        createSensor("PRES-001", SensorType.PRESSURE, SensorStatus.ACTIVE,
                activatedAt, null, inTransit);
        createSensor("GPS-001", SensorType.GPS, SensorStatus.ACTIVE,
                activatedAt, null, inTransit);
        createSensor("ACC-001", SensorType.ACCELERATION, SensorStatus.ACTIVE,
                activatedAt, null, inTransit);
        createSensor("TEMP-002", SensorType.TEMPERATURE, SensorStatus.INACTIVE,
                activatedAt, now.toInstant(), inTransit);
        createSensor("TEMP-003", SensorType.TEMPERATURE, SensorStatus.INACTIVE,
                activatedAt, now.toInstant(), delivered);

        entityManager.flush();
        logger.info("Dados de teste SmartPackaging preparados.");
    }

    private Package createPackage(int id, PackageStatus status, PackageType type,
                                  Date deliveredAt, Order order) {
        Package existing = entityManager.find(Package.class, id);
        if (existing != null) {
            return existing;
        }
        // A entidade atual usa externalID int e packageType String.
        Package pkg = new Package(id, id, status, type.name(), deliveredAt, order, null);
        entityManager.persist(pkg);
        order.getPackages().add(pkg);
        return pkg;
    }

    private void createSensor(String id, SensorType type, SensorStatus status,
                              Instant activatedAt, Instant deactivatedAt, Package pkg) {
        if (entityManager.find(Sensor.class, id) == null) {
            entityManager.persist(new Sensor(id, type, status,
                    activatedAt, deactivatedAt, pkg));
        }
    }
}
