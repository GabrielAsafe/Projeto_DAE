package pt.ulo.estg.dei.ei.dae.smartpackaging.Events;

/**
 * Evento a publicar pela logística na transição do volume para DELIVERED.
 * A publicação e o observador de desativação pertencem ao EP03 (Pessoa 1).
 */
public class PackageDelivered implements DomainEvent {

    private final int packageId;

    public PackageDelivered(int packageId) {
        this.packageId = packageId;
    }

    public int getPackageId() {
        return packageId;
    }
}
