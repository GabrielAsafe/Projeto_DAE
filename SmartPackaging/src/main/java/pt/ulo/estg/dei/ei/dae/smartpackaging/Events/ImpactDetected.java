package pt.ulo.estg.dei.ei.dae.smartpackaging.Events;

/**
 * Evento da monitorização: uma leitura de aceleração excedeu o limiar.
 * O identificador da leitura persistida permite recuperar o sensor, o valor,
 * a unidade e o instante da leitura para criar o alerta.
 * Só deve ser publicado após guardar uma leitura aceite.
 */
public class ImpactDetected implements DomainEvent {

    private final Long readingId;

    public ImpactDetected(Long readingId) {
        this.readingId = readingId;
    }

    public Long getReadingId() {
        return readingId;
    }
}