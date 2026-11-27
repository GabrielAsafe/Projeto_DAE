Eu dividiria o projeto entre 3 pessoas por módulos funcionais, e não simplesmente uma pessoa para frontend, outra para backend e outra para a base de dados.

Assim, cada pessoa consegue desenvolver uma parte do sistema de ponta a ponta, incluindo frontend Nuxt, backend Jakarta EE e integração com PostgreSQL. Isso permite trabalhar em paralelo e reduz a dependência entre os elementos da equipa.

## 1. Divisão de responsabilidades

## Pessoa 1 — Logística e modelo de dados

Responsável pela estrutura principal do sistema.

- Criar entidades JPA: `Customer`, `Order`, `Package`, `Product`, `PackageItem` e `Sensor`.
- Configurar PostgreSQL e relações entre entidades.
- Implementar os endpoints de registo de encomendas, volumes e associação de sensores.
- Implementar a entrega dos volumes e atualização dos estados.
- Desenvolver a interface `LogisticsView` em Nuxt.
- Preparar a importação dos dados iniciais JSON.

## Pessoa 2 — Sensores e monitorização

Responsável pela simulação e processamento de leituras.

- Implementar `SensorReading` e `Alert`.
- Desenvolver `SensorResource` e `MonitoringService`.
- Criar simuladores TypeScript de temperatura, pressão, GPS e aceleração.
- Implementar `SimulationManager`.
- Desenvolver `SensorLabView` em Nuxt.
- Criar os eventos internos `ImpactDetected` e o processamento através de `AlertService`.
- Validar leituras de sensores inativos ou volumes entregues.

## Pessoa 3 — Gestão, cliente e consultas

Responsável pela apresentação e consulta da informação.

- Implementar `ManagementResource` e `CustomerResource`.
- Desenvolver `QueryService` e os DTOs específicos para cada perfil.
- Criar `ManagementView` com encomendas, gráficos, leituras e alertas.
- Criar `CustomerView` com acompanhamento de encomendas e ocorrências.
- Implementar filtros de consulta e histórico.
- Desenvolver a estrutura comum do frontend, incluindo `ApiClient` e `AuthStore`.

## 2. Distribuição técnica

| Componente                  | Pessoa 1 | Pessoa 2 | Pessoa 3 |
| --------------------------- | -------- | -------- | -------- |
| Modelo JPA principal        |          |          |          |
| PostgreSQL e dados iniciais |          |          |          |
| API Logística               |          |          |          |
| API Sensores                |          |          |          |
| Simuladores                 |          |          |          |
| Eventos e alertas           |          |          |          |
| API Gestão                  |          |          |          |
| API Cliente                 |          |          |          |
| Interface Logística         |          |          |          |
| Interface Sensores          |          |          |          |
| Interfaces Gestão e Cliente |          |          |          |
| Testes de integração        |          |          |          |

A autenticação e autorização seriam uma responsabilidade transversal: a Pessoa 1 poderia implementar a parte do backend, e a Pessoa 3 a integração no Nuxt, após decisão conjunta sobre a abordagem.

## 3. Como trabalhar em paralelo?

O principal desafio é que alguns componentes dependem de outros.

```mermaid
flowchart TD
    A["Equipa: definir endpoints e DTOs"]
    P1["Pessoa 1: Logística e entidades"]
    P2["Pessoa 2: Sensores e simulação"]
    P3["Pessoa 3: Gestão e cliente"]
    I["Integração das funcionalidades"]
    T["Testes completos e entrega"]
    A --> P1
    A --> P2
    A --> P3
    P1 --> I
    P2 --> I
    P3 --> I
    I --> T
```

**Imagem vetorial para consulta ou exportação:** [SVG](imagens/divisao_trabalho.svg) · [PNG](imagens/divisao_trabalho.png)

![Organização do trabalho](imagens/divisao_trabalho.svg)

Para evitar que a Pessoa 2 fique bloqueada à espera da criação das entidades JPA, ou que a Pessoa 3 fique à espera dos endpoints, definiria primeiro os contratos REST e os formatos JSON.

### Proposta de execução em 4 semanas

| Semana | Pessoa 1                                   | Pessoa 2                             | Pessoa 3                           |
| ------ | ------------------------------------------ | ------------------------------------ | ---------------------------------- |
| 1      | Configurar backend, PostgreSQL e entidades | Estrutura dos simuladores e payloads | Estrutura Nuxt, rotas e API Client |
| 2      | APIs de logística e interface              | API de sensores e simuladores        | APIs de consulta e DTOs            |
| 3      | Entrega de volumes e validações            | Eventos, alertas e regras            | Interfaces gestão e cliente        |
| 4      | Testes e correções                         | Testes e correções                   | Testes e correções                 |

Este calendário é indicativo e depende da experiência da equipa e do prazo do projeto.

## 4. A regra mais importante

Não esperaria pelo fim das quatro semanas para integrar tudo. No final da segunda semana, tentaria garantir que já funciona um fluxo completo:

Registar encomenda → Associar sensor → Enviar leitura → Guardar na base de dados → Consultar leitura.

Esse fluxo é o núcleo do projeto. Depois, os alertas, gráficos, histórico e diferentes vistas tornam-se extensões de uma base funcional.

## 5. A divisão é equilibrada?

Em termos de esforço, considero-a relativamente equilibrada, mas há duas observações importantes.

A Pessoa 1 tem maior responsabilidade no início porque define entidades e relações utilizadas pelas outras pessoas. Deve concluir o modelo principal cedo.

A Pessoa 3 tem bastante trabalho de frontend porque desenvolve duas interfaces distintas. Para equilibrar, as Pessoas 1 e 2 devem implementar integralmente as suas próprias páginas Nuxt, deixando a Pessoa 3 concentrada nas consultas e apresentação dos dados.

Eu escolheria esta divisão para o vosso projeto. Permite que todos trabalhem com Java e TypeScript, que cada um consiga explicar uma funcionalidade completa na apresentação e que a integração aconteça progressivamente.

Uma última recomendação: cada pessoa deve fazer os testes unitários e de API do seu módulo, enquanto os testes de integração e a documentação OpenAPI ficam sob responsabilidade conjunta.
