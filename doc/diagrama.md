Proponho criarmos quatro diagramas:

1. Frontend — Diagrama de classes/componentes: interfaces Nuxt, serviços REST e simuladores.
2. Backend — Diagrama de classes de domínio: entidades JPA, relações e enums.
3. Backend — Diagrama de classes de serviços: recursos REST, serviços de negócio, repositórios e processamento de eventos.
4. Diagrama de sequência: fluxo completo desde a logística até às leituras, ocorrências e consultas.

Os diagramas abaixo estão em Mermaid para podermos editá-los à medida que formos tomando decisões.

# 1. Frontend — Organização em Nuxt

Quero manter uma separação muito importante:

- As Views apresentam informações e permitem executar operações.
- Os API Services comunicam com o backend.
- Os Simulators emulam dispositivos físicos.
- O SimulationManager coordena as simulações.
- O AuthStore mantém o contexto de autenticação e as permissões relevantes para a interface.

A ideia é que os simuladores não dependam da página de gestão nem da página do cliente.

## UML — Frontend

```mermaid
classDiagram
    direction LR
    class LogisticsView {
        +registerPackage()
        +associateSensors()
        +deliverPackage()
    }
    class SensorLabView {
        +startSimulation()
        +stopSimulation()
        +triggerImpact()
    }
    class ManagementView {
        +loadOrders()
        +loadSensorReadings()
        +loadAlerts()
    }
    class CustomerView {
        +loadMyOrders()
        +loadTracking()
    }
    class ApiClient {
        +get(path)
        +post(path, body)
        +patch(path, body)
    }
    class AuthStore {
        +currentUser
        +role
        +accessToken
    }
    class SimulationManager {
        +start(sensorId)
        +stop(sensorId)
        +stopAll()
    }
    class SensorSimulator {
        <<interface>>
        +sensorId
        +generateReading()
    }
    class TemperatureSimulator {
        +generateReading()
    }
    class PressureSimulator {
        +generateReading()
    }
    class GPSSimulator {
        +generateReading()
    }
    class AccelerationSimulator {
        +generateReading()
        +simulateImpact(g)
    }
    LogisticsView ..> ApiClient : usa
    SensorLabView ..> ApiClient : envia leituras
    ManagementView ..> ApiClient : consulta
    CustomerView ..> ApiClient : consulta
    SensorLabView ..> SimulationManager : controla
    SimulationManager o-- SensorSimulator : gere
    TemperatureSimulator ..|> SensorSimulator
    PressureSimulator ..|> SensorSimulator
    GPSSimulator ..|> SensorSimulator
    AccelerationSimulator ..|> SensorSimulator
    SimulationManager ..> ApiClient : envia via
    LogisticsView ..> AuthStore : permissões UI
    ManagementView ..> AuthStore : permissões UI
    CustomerView ..> AuthStore : permissões UI
```

**Imagem vetorial para consulta ou exportação:** [SVG](imagens/frontend_classes.svg) · [PNG](imagens/frontend_classes.png)

![UML do frontend](imagens/frontend_classes.svg)

Este é um modelo UML lógico. Em Nuxt, as Views serão componentes Vue e os serviços poderão ser composables ou módulos TypeScript, não necessariamente classes concretas.

### O que considero importante neste desenho

1\. `SimulationManager` não representa um sensor.

É responsável por controlar os simuladores: iniciar, parar e definir a frequência de geração das leituras. Cada simulador produz um payload adequado ao seu tipo.

2\. `SensorSimulator` é uma interface.

Assim conseguimos implementar comportamentos diferentes sem alterar o mecanismo de envio de dados.

Por exemplo, `TemperatureSimulator` pode gerar pequenas oscilações em torno de -18 °C. O `GPSSimulator` pode percorrer uma lista de coordenadas. O `AccelerationSimulator` pode gerar impactos em resposta a uma ação do utilizador.

3\. Todos os simuladores utilizam o mesmo `ApiClient`.

Não precisam de conhecer os detalhes internos do backend. Apenas enviam HTTP com JSON.

4\. O `AuthStore` não determina a segurança real.

Controla a navegação e a interface, mas o backend continua responsável por autorizar pedidos.

### Estrutura de diretórios possível

```text
frontend/
├── pages/
│   ├── logistics/
│   ├── sensors/
│   ├── management/
│   └── customer/
│
├── components/
│   ├── orders/
│   ├── packages/
│   ├── sensors/
│   └── charts/
│
├── services/
│   └── api.ts
│
├── simulators/
│   ├── SensorSimulator.ts
│   ├── SimulationManager.ts
│   ├── TemperatureSimulator.ts
│   ├── PressureSimulator.ts
│   ├── GPSSimulator.ts
│   └── AccelerationSimulator.ts
│
├── stores/
│   └── auth.ts
│
└── types/
    ├── order.ts
    ├── sensor.ts
    └── reading.ts
```

Uma vantagem desta organização é que podemos, futuramente, substituir os simuladores TypeScript por produtores externos de dados sem modificar as interfaces de gestão e acompanhamento.

Se quisermos simulações contínuas mesmo com o browser fechado, podemos reutilizar o protocolo JSON num processo de simulação autónomo.

# 2. Backend — Diagrama de classes de domínio

Aqui já estamos a representar aquilo que será persistido através de JPA no PostgreSQL.

A tua proposta original continua a ser a base:

`Customer → Order → Package → Sensor → SensorReading`

Acrescentamos `Product`, `PackageItem` e `Alert`, além dos tipos enumerados.

## UML — Modelo de domínio

```mermaid
classDiagram
    direction LR
    class Customer {
        +Long id
        +String name
        +String email
    }
    class Order {
        +Long id
        +String externalId
        +Instant registeredAt
    }
    class Package {
        +Long id
        +String externalId
        +PackageStatus status
        +PackageType packagingType
        +Instant deliveredAt
    }
    class PackageItem {
        +Long id
        +int quantity
    }
    class Product {
        +Long id
        +String sku
        +String name
    }
    class Sensor {
        +String id
        +SensorType type
        +SensorStatus status
        +Instant activatedAt
        +Instant deactivatedAt
    }
    class SensorReading {
        +Long id
        +Instant receivedAt
        +BigDecimal numericValue
        +BigDecimal latitude
        +BigDecimal longitude
    }
    class Alert {
        +Long id
        +AlertType type
        +Instant createdAt
        +String description
    }
    class SensorType {
        <<enumeration>>
        TEMPERATURE
        PRESSURE
        ACCELERATION
        GPS
    }
    class SensorStatus {
        <<enumeration>>
        ACTIVE
        INACTIVE
    }
    class PackageStatus {
        <<enumeration>>
        REGISTERED
        IN_TRANSIT
        DELIVERED
    }
    class PackageType {
        <<enumeration>>
        ORIGINAL
        ISOTHERMAL
        CARDBOARD
    }
    class AlertType {
        <<enumeration>>
        IMPACT
        TEMPERATURE_OUT_OF_RANGE
    }
    Customer "1" --> "0..*" Order : encomendas
    Order "1" *-- "1..*" Package : volumes
    Package "1" *-- "0..*" PackageItem : itens
    PackageItem "0..*" --> "1" Product : produto
    Package "1" --> "0..*" Sensor : associação atual
    Sensor "1" --> "0..*" SensorReading : leituras
    Package "1" --> "0..*" Alert : ocorrências
    Sensor ..> SensorType : tipo
    Sensor ..> SensorStatus : estado
    Package ..> PackageStatus : estado
    Package ..> PackageType : embalagem
    Alert ..> AlertType : tipo
```

**Imagem vetorial para consulta ou exportação:** [SVG](imagens/dominio_classes.svg) · [PNG](imagens/dominio_classes.png)

![Modelo de domínio](imagens/dominio_classes.svg)

Há várias decisões aqui que vale a pena justificar.

### A. `Sensor` é uma entidade, mas não executa a simulação

O `Sensor` representa um dispositivo físico conhecido pelo sistema, identificado por uma chave única.

O `TemperatureSimulator` representa o software que emula esse dispositivo.

São responsabilidades diferentes e podemos associar ambos pelo `sensorId`.

### B. `SensorReading` é o início de uma arquitetura preparada para análise de dados

Este é um excelente ponto da tua observação sobre um futuro Data Mart.

Cada leitura pode funcionar como um facto analítico, associado a dimensões como sensor, tipo de sensor, tempo, encomenda, volume e produto.

O importante é manter dados estruturados e timestamps consistentes, em vez de armazenar apenas grandes documentos JSON.

Por exemplo, um futuro Data Mart poderia ter:

`FactSensorReading → DimSensor, DimTime, DimPackage, DimProduct`

Não precisamos de implementar esse Data Mart agora, mas podemos desenhar o modelo operacional de forma a não dificultar a sua construção.

Também temos de reconhecer que as leituras são heterogéneas. Temperatura e aceleração têm valores escalares; GPS tem coordenadas. Por isso, o diagrama propõe campos numéricos opcionais, com validação segundo o tipo de sensor.

### C. `Alert` é persistente, mas `ImpactDetected` é um evento

Esta distinção é importante.

O evento `ImpactDetected` representa algo que acabou de acontecer. Pode desencadear operações.

O `Alert` representa a ocorrência registada, que depois pode ser consultada pelo gestor e pelo cliente.

Um evento não tem obrigatoriamente de ser uma entidade JPA.

Da mesma forma, `PackageDelivered` pode ser um evento interno que resulta da mudança de estado de um volume.

Para o gestor obter informação granular, o que é estritamente necessário é uma resposta JSON adequada. Os eventos internos ajudam a separar o processamento das leituras da criação de alertas e das notificações, mas não são, por si só, obrigatórios para cumprir essa consulta.

### D. O estado do sensor não substitui o estado do volume

Podemos ter um sensor ativo, mas um volume já entregue. Nesse caso, a leitura tem de ser ignorada.

O estado efetivo da monitorização depende das duas informações.

Além disso, não podemos concluir automaticamente que a bateria acabou só porque o sensor deixou de comunicar. Para reconhecer esse caso, precisaríamos de uma comunicação explícita ou de uma regra adicional de deteção de inatividade.

### E. A relação direta Package–Sensor assume associação atual

Para a primeira implementação, um sensor está associado a um volume de cada vez.

Se quisermos suportar reutilização de sensores mantendo o histórico completo das associações, substituiremos essa relação por uma entidade `SensorAssignment`.

Não introduziria essa entidade já, a menos que decidamos incluir reutilização como funcionalidade.

# 3. Backend — Recursos REST, serviços e eventos

O diagrama seguinte representa a organização interna do backend Jakarta EE.

Aqui usaria uma arquitetura modular com inspiração em arquitetura hexagonal, sem criar microserviços independentes.

Os recursos REST são a entrada HTTP, os serviços implementam casos de uso e os repositórios tratam da persistência.

## UML — Serviços do backend

```mermaid
classDiagram
    direction LR
    class LogisticsResource {
        +registerPackage()
        +deliverPackage()
    }
    class SensorResource {
        +receiveReading()
    }
    class ManagementResource {
        +getAllOrders()
        +getSensorHistory()
        +getAlerts()
    }
    class CustomerResource {
        +getMyOrders()
        +getMyAlerts()
    }
    class LogisticsService {
        +registerPackage()
        +markDelivered()
    }
    class MonitoringService {
        +processReading()
        +checkSensorActivity()
    }
    class QueryService {
        +getManagerOrderView()
        +getCustomerOrderView()
    }
    class EventPublisher {
        +publish(event)
    }
    class AlertService {
        +onImpactDetected()
        +onPackageDelivered()
    }
    class OrderRepository {
        +findByExternalId()
        +save()
    }
    class PackageRepository {
        +findById()
        +save()
    }
    class SensorRepository {
        +findById()
        +save()
    }
    class ReadingRepository {
        +save()
        +findLatest()
        +findHistory()
    }
    class AlertRepository {
        +save()
        +findByPackage()
    }
    class DomainEvent {
        <<interface>>
    }
    class ImpactDetected {
        +packageId
        +sensorId
        +accelerationG
        +occurredAt
    }
    class PackageDelivered {
        +packageId
        +deliveredAt
    }
    LogisticsResource --> LogisticsService
    SensorResource --> MonitoringService
    ManagementResource --> QueryService
    CustomerResource --> QueryService
    LogisticsService --> OrderRepository
    LogisticsService --> PackageRepository
    LogisticsService --> SensorRepository
    MonitoringService --> SensorRepository
    MonitoringService --> PackageRepository
    MonitoringService --> ReadingRepository
    QueryService --> OrderRepository
    QueryService --> ReadingRepository
    QueryService --> AlertRepository
    LogisticsService --> EventPublisher : PackageDelivered
    MonitoringService --> EventPublisher : ImpactDetected
    EventPublisher --> AlertService : eventos CDI
    AlertService --> AlertRepository
    ImpactDetected ..|> DomainEvent
    PackageDelivered ..|> DomainEvent
```

**Imagem vetorial para consulta ou exportação:** [SVG](imagens/backend_servicos.svg) · [PNG](imagens/backend_servicos.png)

![Serviços do backend](imagens/backend_servicos.svg)

### Porque separaria `MonitoringService` de `AlertService`?

Porque receber uma leitura e gerar uma ocorrência são responsabilidades diferentes.

O `MonitoringService` tem como função validar e registar os dados recebidos.

Se a leitura corresponder a um impacto, poderá emitir um `ImpactDetected`.

O `AlertService` reage ao evento, cria uma ocorrência persistente e, futuramente, pode coordenar uma notificação por e-mail.

Podemos implementar isto com eventos CDI dentro da própria aplicação Jakarta EE, sem RabbitMQ, Kafka ou outro serviço externo.

Para uma versão mais robusta, precisaríamos de assegurar que o processamento dos eventos e das transações é consistente, particularmente se introduzirmos notificações externas. Para já, eventos internos síncronos são uma opção suficientemente simples.

### Onde entram os JSON diferentes do gestor e do cliente?

No `QueryService`, através de DTOs separados.

O gestor pode receber:

```json
{
  "orderId": 23456,
  "packageId": 2,
  "sensorId": "ACC-002",
  "eventType": "IMPACT",
  "accelerationG": 5.0,
  "occurredAt": "2026-10-12T14:35:00Z"
}
```

O cliente pode receber:

```json
{
  "orderId": 23456,
  "product": "Televisão ABC",
  "eventType": "IMPACT",
  "message": "O produto sofreu um forte impacto."
}
```

A mesma ocorrência pode produzir diferentes modelos de resposta, sem duplicar os dados persistidos.

Isto resolve a distinção entre gestão e cliente de forma mais sólida do que simplesmente esconder campos no frontend.

# 4. Diagrama de sequência — Ciclo completo de monitorização

Este diagrama demonstra como os componentes colaboram durante a execução da aplicação.

É particularmente útil para validar o cenário dos gelados e das televisões e para apresentar o projeto na prova oral.

```mermaid
sequenceDiagram
    autonumber
    actor L as Logística
    participant LR as LogisticsResource
    participant LS as LogisticsService
    participant DB as PostgreSQL
    participant S as SensorSimulator
    participant SR as SensorResource
    participant MS as MonitoringService
    participant EA as Event / AlertService

    L->>LR: POST /orders (encomenda e primeiro volume)
    LR->>LS: registerPackage(dto)
    LS->>DB: Persistir encomenda, volume e sensores
    DB-->>LS: Confirmação
    LS-->>LR: Volume registado
    LR-->>L: 201 Created
    Note over L,S: Logística ativa o sensor simulado
    loop Intervalos regulares ou impactos
        S->>SR: POST /sensors/{id}/readings (JSON)
        SR->>MS: processReading(dto)
        MS->>DB: Consultar sensor e volume
        alt Sensor ativo e volume não entregue
            MS->>DB: Guardar leitura com timestamp
            opt Leitura de impacto
                MS->>EA: ImpactDetected
                EA->>DB: Persistir Alert
            end
            MS-->>SR: Leitura processada
        else Sensor inativo ou volume entregue
            MS-->>SR: Leitura ignorada
        end
    end
    L->>LR: PATCH volume para DELIVERED
    LR->>LS: markDelivered(packageId)
    LS->>DB: Atualizar volume e sensores
    LS->>EA: PackageDelivered
    LS-->>LR: Estado atualizado
    LR-->>L: Confirmação da entrega
```

**Imagem vetorial para consulta ou exportação:** [SVG](imagens/ciclo_sequencia.svg) · [PNG](imagens/ciclo_sequencia.png)

![Sequência de monitorização](imagens/ciclo_sequencia.svg)

Aqui está também a resposta a uma preocupação tua: não precisamos de enviar o objeto `Order` completo em cada comunicação.

A logística comunica alterações estruturais à encomenda e aos volumes. Os sensores comunicam apenas as leituras. Os serviços do backend associam essa informação e constroem os JSON completos quando alguém os solicita.

# 5. Decisões arquiteturais que já podemos consolidar

| Decisão             | Proposta                                    |
| ------------------- | ------------------------------------------- |
| Arquitetura         | Monólito modular Jakarta EE + Nuxt          |
| Persistência        | Entidades JPA em PostgreSQL                 |
| Comunicação externa | REST com JSON                               |
| Simuladores         | TypeScript, separados do domínio            |
| Sensores físicos    | Entidades JPA identificáveis                |
| Leituras            | Registos persistentes, associados ao sensor |
| Tipos e estados     | Enums Java                                  |
| Ocorrências         | Eventos internos + `Alert` persistente      |
| Consultas           | DTOs específicos para gestor e cliente      |
| Dados iniciais      | Importação de JSON no arranque              |

## 6. Dois diagramas adicionais que considero importantes

Agora que temos a estrutura de classes, ainda faltam dois diagramas UML que vão ajudar bastante a eliminar ambiguidades.

Diagrama de estados de `Package` e `Sensor`

Para especificar quando um sensor passa a ativo, o que acontece quando a bateria acaba, como processar uma entrega e quando devemos ignorar leituras.

Diagrama de casos de uso

Para definir exatamente as funcionalidades disponíveis para Logística, Sensor, Gestor e Cliente. Vai também servir de base para a especificação dos endpoints da primeira entrega.

A minha preferência é resolver primeiro o diagrama de estados. A estrutura do domínio está suficientemente definida, mas as transições de estado vão determinar algumas regras essenciais de implementação, nomeadamente a ativação, desativação, entrega parcial e tratamento de mensagens recebidas fora de ordem.

Depois disso, conseguimos transformar estes diagramas numa especificação REST bastante precisa, sem inventar operações que o modelo não suporta.
