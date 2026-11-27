Para o sistema que desenhámos, com frontend Nuxt (Vue/TypeScript), backend Jakarta EE (Java) e PostgreSQL, proponho uma API REST com JSON, organizada por funcionalidades.

O objetivo é permitir que os quatro módulos do frontend — Logística, Simuladores, Gestão e Cliente — comuniquem com o backend sem aceder diretamente à base de dados.

## 1. Arquitetura de comunicação

```mermaid
flowchart LR
    subgraph F["Frontend — Nuxt / Vue / TypeScript"]
        L["Logística"]
        S["Simuladores de sensores"]
        G["Gestão"]
        C["Cliente"]
        A["ApiClient"]
        L --> A
        S --> A
        G --> A
        C --> A
    end
    subgraph B["Backend — Jakarta EE"]
        R["REST Resources"]
        N["Services de negócio"]
        J["Repositories JPA"]
        E["Eventos internos CDI"]
        R --> N
        N --> J
        N <--> E
    end
    A -->|"HTTP REST / JSON"| R
    J --> P[("PostgreSQL")]
```

**Imagem vetorial para consulta ou exportação:** [SVG](imagens/api_arquitetura.svg) · [PNG](imagens/api_arquitetura.png)

![Arquitetura de comunicação](imagens/api_arquitetura.svg)

O endereço base seria, por exemplo:

`http://localhost:8080/api/v1`

## 2. APIs propostas

Estas são as rotas que eu definiria a partir dos diagramas UML. São uma proposta de contrato REST, não endpoints já implementados.

### A. API de Logística

Responsável por registar encomendas, volumes, associar sensores e confirmar entregas.

| Método  | Endpoint                 | Funcionalidade                           |
| ------- | ------------------------ | ---------------------------------------- |
| `POST`  | `/orders`                | Registar encomenda com o primeiro volume |
| `POST`  | `/orders/{id}/packages`  | Adicionar volumes a uma encomenda        |
| `POST`  | `/packages/{id}/sensors` | Associar sensores a um volume            |
| `PATCH` | `/packages/{id}/status`  | Atualizar estado, incluindo entrega      |
| `GET`   | `/orders/{id}`           | Consultar a encomenda registada          |

### B. API de Sensores

Utilizada pelos simuladores de temperatura, pressão, aceleração e GPS.

| Método | Endpoint                 | Funcionalidade                           |
| ------ | ------------------------ | ---------------------------------------- |
| `GET`  | `/sensors/{id}`          | Consultar estado e informações do sensor |
| `POST` | `/sensors/{id}/readings` | Enviar leitura produzida pelo simulador  |
| `GET`  | `/sensors/{id}/readings` | Consultar histórico das leituras         |

Não é necessário criar uma API diferente para cada tipo de sensor. O mesmo endpoint recebe os valores e o backend identifica o tipo pelo sensor registado.

### C. API de Gestão

Disponibiliza informação detalhada para os gestores.

| Método | Endpoint                            | Funcionalidade                   |
| ------ | ----------------------------------- | -------------------------------- |
| `GET`  | `/management/orders`                | Consultar todas as encomendas    |
| `GET`  | `/management/orders/{id}`           | Consultar detalhe completo       |
| `GET`  | `/management/alerts`                | Consultar ocorrências registadas |
| `GET`  | `/management/alerts?packageId={id}` | Filtrar ocorrências por volume   |

O gestor pode ainda consultar o histórico através do endpoint de leituras, mediante autorização.

### D. API do Cliente

Permite que cada cliente acompanhe as suas encomendas, mas sem acesso a dados de outros clientes ou a informações técnicas desnecessárias.

| Método | Endpoint                       | Funcionalidade                   |
| ------ | ------------------------------ | -------------------------------- |
| `GET`  | `/customer/orders`             | Consultar as próprias encomendas |
| `GET`  | `/customer/orders/{id}`        | Acompanhar uma encomenda         |
| `GET`  | `/customer/orders/{id}/alerts` | Consultar ocorrências relevantes |

### E. API de Autenticação

Caso façamos autenticação própria:

| Método | Endpoint      | Funcionalidade                    |
| ------ | ------------- | --------------------------------- |
| `POST` | `/auth/login` | Autenticar utilizador             |
| `GET`  | `/auth/me`    | Consultar identidade e permissões |

Se utilizarmos um fornecedor de identidade externo, estes endpoints podem ser diferentes.

## 3. Exemplo de comunicação real

Imaginemos que o simulador de aceleração deteta um impacto de 5 g num volume.

Pedido do frontend: `POST /api/v1/sensors/ACC-002/readings`

```json
{
  "numericValue": 5.0
}
```

Processamento no backend

O `SensorResource` recebe a leitura. O `MonitoringService` verifica se o sensor está ativo, se o volume não foi entregue e se a leitura representa um impacto. Se aplicável, gera `ImpactDetected`, que é tratado pelo `AlertService`.

Resposta de sucesso

```json
{
  "readingId": 987,
  "status": "RECORDED",
  "alertGenerated": true
}
```

Payloads ilustrativos. O contrato de resposta e as regras de deteção ainda precisam de ser definidos.

Depois, o gestor pode consultar `GET /api/v1/management/alerts` e obter informação técnica sobre o impacto, enquanto o cliente recebe uma mensagem simplificada através da sua API.

## 4. Que componentes do frontend utilizariam cada API?

| Componente Nuxt     | APIs utilizadas                |
| ------------------- | ------------------------------ |
| `LogisticsView`     | Orders, Packages               |
| `SensorLabView`     | Sensors, Readings              |
| `SimulationManager` | Readings, através do ApiClient |
| `ManagementView`    | Management, Readings           |
| `CustomerView`      | Customer                       |
| `AuthStore`         | Auth                           |

O `SimulationManager` não precisa de um endpoint para iniciar e parar a simulação, porque essa operação acontece localmente no frontend. Só as leituras geradas têm de ser enviadas ao backend.

## 5. Organização no backend

Eu criaria os seguintes REST Resources em Jakarta EE:

```text
backend/
└── src/main/java/
    └── .../
        └── resources/
            ├── AuthResource.java
            ├── LogisticsResource.java
            ├── SensorResource.java
            ├── ManagementResource.java
            └── CustomerResource.java
```

Cada Resource pode expor vários endpoints REST, chamar os serviços de negócio e devolver DTOs JSON.

Importante: os eventos `ImpactDetected` e `PackageDelivered` são internos à aplicação, não APIs HTTP. A comunicação com o frontend faz-se pelos REST Resources.

## 6. O que implementaria primeiro?

Começaria pelos seguintes fluxos, nesta ordem:

1. Logística: registar encomenda, volumes e sensores.
2. Sensores: receber leituras de temperatura, pressão, aceleração e GPS.
3. Gestão: consultar encomendas, leituras e ocorrências.
4. Cliente: consultar as próprias encomendas e respetivos alertas.
5. Autenticação e autorização: aplicar controlo de acesso a todos os endpoints relevantes; o desenho da segurança deve ser considerado desde o início.

Para acompanhar dados atualizados, começaria com consultas REST periódicas. Não vejo necessidade inicial de WebSockets ou de um serviço de mensagens externo.

A minha proposta é manter uma única API REST, organizada em cinco Resources, em vez de criar serviços independentes. Isso fica alinhado com o monólito modular Jakarta EE que definimos e reduz a complexidade da implementação.

O próximo passo técnico seria definir os DTOs de request e response de cada endpoint, especialmente para distinguir corretamente os JSON da Logística, dos Sensores, do Gestor e do Cliente.
