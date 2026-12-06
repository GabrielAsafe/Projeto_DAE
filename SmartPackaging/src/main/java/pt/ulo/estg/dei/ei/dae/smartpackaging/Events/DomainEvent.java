package pt.ulo.estg.dei.ei.dae.smartpackaging.Events;

/**
 * Contrato comum dos acontecimentos do domínio publicados pelo CDI.
 * Um evento comunica um facto já ocorrido; não é uma entidade JPA
 * nem um DTO da API REST. Esta interface permite partilhar o publicador
 * entre a logística (Pessoa 1) e a monitorização (Pessoa 2).
 */
public interface DomainEvent {
}
