# Eventos CDI — SmartPackaging

## Objetivo

Os eventos comunicam factos do domínio dentro do backend Jakarta EE.
Uma chamada direta pede a outro Bean que execute uma operação; um evento
anuncia um acontecimento aos componentes interessados. Não são entidades JPA,
DTOs REST, mensagens persistentes nem notificações enviadas ao frontend.

`DomainEvent` é a interface comum (não é obrigatória para o CDI).
`EventPublisher` é um bean CDI `@ApplicationScoped`, com `@Inject
Event<DomainEvent>`. O método `publish()` chama `fire()`. O CDI distribui
o evento aos observadores `@Observes` compatíveis com o tipo concreto.

A publicação é síncrona: os observadores imediatos terminam antes de
`fire()` retornar. O retorno é `void`. Não existe um commit automático
por publicar um evento. Com EJBs `REQUIRED` e observadores imediatos,
a criação da leitura e do alerta deve participar na mesma transação.
Confirmar esta integração no WildFly; não usar `fireAsync()` para um
alerta cujo ID precisa de ser devolvido na mesma resposta HTTP.

## Responsabilidades e estado

| Evento | Publicador pretendido | Observador pretendido | Estado após a correção |
| --- | --- | --- | --- |
| `ImpactDetected` | `MonitoringBean` | `AlertBean.onImpactDetected()` | Pipeline implementada; testar no WildFly |
| `PackageDelivered` | Bean de logística, EP03 | `SensorBean` ou componente de logística acordado | Classe implementada; falta publicação e observador no EP03 |
| `TemperatureOutOfRange` | A definir | A definir | Opcional até serem acordados regras e limiares |

`DomainEvent` e `EventPublisher` são partilhados. A Pessoa 2 implementa
o impacto; a Pessoa 1 é responsável pela entrega e desativação dos sensores.
Outros eventos (`OrderDelivered`, `SensorActivated`, `SensorDeactivated`,
`ReadingRecorded`, `AlertCreated`) são extensões possíveis, não tarefas
adicionais confirmadas.

## Pipeline 1 — ImpactDetected (EP06)

```mermaid
flowchart TD
    A["Simulador: POST /api/v1/sensors/{id}/readings"] --> B[SensorService]
    B --> C[MonitoringBean: consultar sensor]
    C --> D{Sensor existe?}
    D -- Não --> X[404]
    D -- Sim --> E{Ativo e volume não entregue?}
    E -- Não --> Y[200 IGNORED: sem leitura e sem alerta]
    E -- Sim --> F{Campos válidos?}
    F -- Não --> Z[422]
    F -- Sim --> G[SensorReading: timestamp e unidade]
    G --> H[ReadingBean: persist e flush]
    H --> I{isImpact com limiar configurado?}
    I -- Não --> N[alertGenerated=false, alertId=null]
    I -- Sim --> J[ImpactDetected: readingId]
    J --> K[EventPublisher.fire via CDI]
    K --> L[AlertBean: Observes e persist Alert]
    L --> M[MonitoringBean: consultar alerta pela leitura]
    M --> O[alertGenerated=true, alertId real]
    N --> P[ReadingResponseDTO: RECORDED]
    O --> P
    P --> Q[SensorService: 201 Created]
```

1. O sensor determina o tipo da leitura; o servidor gera `receivedAt`.
2. Uma leitura ignorada termina antes da persistência e não publica eventos.
3. `SensorReading.isImpact(threshold)` usa comparação estritamente superior
   ao limiar de fábrica, apenas para `ACCELERATION`.
4. `ImpactDetected` transporta o ID da leitura. O observador recupera a
   leitura e cria `Alert` do tipo `IMPACT`, associado ao volume e à leitura.
5. O publicador não recebe o `Alert` diretamente. Uma solução proposta é
   consultar o alerta por `readingId` e tipo `IMPACT`, após `fire()` e antes
   de construir a resposta. Garantir no máximo um alerta IMPACT por leitura
   se essa for a regra acordada.
6. Se a criação esperada do alerta falhar, a operação não deve comunicar
   sucesso falso; garantir rollback da leitura e do alerta em conjunto.

**Estado:** o limiar é configurável pela propriedade JVM
`smartpackaging.impact.threshold.g`, com valor provisório de 3.0 g.
O EP06 consulta o alerta por leitura após a publicação síncrona e devolve
`alertGenerated` e `alertId`. Falta confirmar o limiar e testar a transação e o CDI.

## Pipeline 2 — PackageDelivered (EP03, proposta)

```mermaid
flowchart TD
    A["Logística: PATCH /api/v1/packages/{id}/status"] --> B[WS de logística]
    B --> C[Bean responsável pelo volume]
    C --> D{Transição válida para DELIVERED?}
    D -- Sim --> E[Atualizar estado e data do volume]
    E --> F[PackageDelivered: packageId]
    F --> G[EventPublisher via CDI]
    G --> H[Observador: desativar sensores associados]
    H --> I[Atualizar status e deactivatedAt]
    I --> J[Commit da operação e resposta HTTP]
    D -- Não --> K[Tratar outro estado ou erro de transição]
```

Publicar uma vez na transição efetiva para `DELIVERED`, não quando
chega uma leitura. A entrega deve desativar os sensores mesmo que nunca
mais transmitam. O evento deve identificar o volume (`packageId`, com o
tipo de ID acordado pelo grupo); pode incluir o instante da entrega.

O antigo `DeliveredDetected` foi substituído por `PackageDelivered`,
que recebe `packageId`. O `MonitoringBean` já não publica a entrega.
Falta integrar a publicação e o observador com a Pessoa 1 no EP03.

A verificação do EP06 continua necessária, mesmo após implementar o evento:
sensor inativo ou volume entregue implica `200 IGNORED`, sem persistência
nem alerta. A concorrência entre entrega e receção deve ser testada e
protegida transacionalmente (por exemplo, estratégia comum de locking).

## Casos de teste

- Aceleração abaixo ou igual ao limiar: 201, leitura guardada, sem alerta.
- Aceleração acima: 201, leitura e alerta guardados, `alertId` real.
- Temperatura, pressão e GPS válidos: 201, sem alerta de impacto.
- Sensor inativo ou volume entregue: 200 IGNORED, nenhum novo registo.
- Entrega de um volume sem novas leituras: todos os seus sensores inativos.
- Falha do observador de impacto: verificar rollback e ausência de sucesso falso.
- Entrega concorrente com leitura: verificar que não há leitura aceite após
  a entrega efetiva.
- Validar permissões por perfil conforme EP03 e EP06.

## Referências do projeto

- API corrigida, EP03 (p. 4), EP06 (pp. 7–9), EP08 (pp. 10–11).
- Guia Pessoa 2, pp. 2, 4 e 8: proposta de eventos e dependências.
- O guia não substitui o enunciado oficial nem o contrato REST.
- Este documento descreve a arquitetura e o estado após a correção;
  não certifica a execução no WildFly.
