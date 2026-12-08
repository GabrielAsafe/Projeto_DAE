package pt.ulo.estg.dei.ei.dae.smartpackaging.Events;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;

/**
 * Publicador comum dos eventos do SmartPackaging.
 * O CDI distribui cada evento pelos observadores compatíveis com o seu tipo.
 * fire() é síncrono: os observadores imediatos executam antes do retorno.
 * Não devolve o resultado dos observadores nem garante, por si só, a persistência.
 */
@ApplicationScoped
public class EventPublisher {

    @Inject
    private Event<DomainEvent> events;

    /**
     * Publica um facto do domínio. A transação depende do contexto do
     * publicador e dos observadores; este método não faz commit.
     */
    public void publish(DomainEvent event) {
        events.fire(event);
    }
}