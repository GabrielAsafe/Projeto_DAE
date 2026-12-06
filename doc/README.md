Vamos continuar pelo **EP05 — Consultar um sensor**. Antes de avançarmos para o EP06, vamos terminar um endpoint completo e testá-lo.

Voltei a consultar o teu último ZIP para utilizar os nomes das classes e dos métodos que já criaste.

## **1. Em que ponto estamos?**

**SensorResource**

Vamos implementar agora

**MonitoringService**\
`consultarSensor(String id)`

Parcialmente implementado

**SensorRepository**\
`find(id)`

Implementado

**ReadingRepository**\
`findLatest(id)`

Implementado

PostgreSQL

## **2. O que é um Resource?**

Nas aulas, utilizávamos classes como `StudentService` para implementar os endpoints REST.

No vosso projeto, chamamos a essas classes **Resources**, para não confundir com os Services que contêm a lógica de negócio.

| Nas aulas        | No vosso projeto                   |
| ---------------- | ---------------------------------- |
| `StudentService` | `SensorResource`                   |
| `StudentBean`    | `MonitoringService` + Repositories |

O Resource é responsável por receber pedidos HTTP e devolver respostas HTTP.

## **3. O que exige o EP05?**

Segundo a página 7 da especificação da API:

| Propriedade        | Valor                         |
| ------------------ | ----------------------------- |
| Método             | GET                           |
| URL                | `/api/v1/sensors/{id}`        |
| Parâmetro          | `String id`                   |
| Sucesso            | 200 OK                        |
| Sensor inexistente | 404 Not Found                 |
| Perfis             | LOGISTICS, SIMULATOR, MANAGER |

DAE-2026-27-API-Projeto-2024108236-2024108191-2024108247-corrigido(1).pdf

## **4. Criar o SensorResource.java**

Na tua pasta `Resources`, cria a classe:

```
package pt.ulo.estg.dei.ei.dae.smartpackaging.Resources;

import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import pt.ulo.estg.dei.ei.dae.smartpackaging.DTO.SensorDTO;
import pt.ulo.estg.dei.ei.dae.smartpackaging.Services.MonitoringService;

@Path("/v1/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    @EJB
    private MonitoringService monitoringService;

    @GET
    @Path("/{id}")
    public Response getSensor(@PathParam("id") String id) {

        SensorDTO sensor = monitoringService.consultarSensor(id);

        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(sensor).build();
    }
}
```

### **O que significa cada anotação?**

| Anotação     | Finalidade                                                    |
| ------------ | ------------------------------------------------------------- |
| `@Path`      | Define o caminho do endpoint                                  |
| `@Produces`  | Define o formato da resposta                                  |
| `@Consumes`  | Define o formato dos dados recebidos, útil para o futuro POST |
| `@EJB`       | Injeta o MonitoringService                                    |
| `@GET`       | Identifica o método HTTP                                      |
| `@PathParam` | Extrai um parâmetro do URL                                    |

## **5. Porque utilizei&#x20;**`/v1/sensors`**&#x20;e não&#x20;**`/api/v1/sensors`**?**

No teu projeto já existe a classe `HelloApplication.java`:

```
@ApplicationPath("/api")
public class HelloApplication extends Application {

}
```

Portanto, o caminho completo é construído desta forma:

`/api`

\+

`/v1/sensors`

\+

`/{id}`

`/api/v1/sensors/TEMP-001`

Não precisas de alterar a classe `HelloApplication`.

## **6. O que ainda falta para terminar o EP05?**

**EP05 — Checklist**

0/8

Criar SensorResource

Implementar exceção personalizada para sensor inexistente

Preencher packageId no MonitoringService

Adicionar permissões com @RolesAllowed

Testar sensor existente

Testar sensor inexistente

Testar sensor sem leituras

Fazer commit e push

Para já, utilizei o `return null` que já tens no `MonitoringService` para devolver o erro 404. Posteriormente, vamos substituí-lo pelas exceções personalizadas, seguindo a metodologia das aulas.

Também não alterei as entidades da Pessoa 1. A associação ao volume e o erro de compilação em `Sensor.java` continuam a ser dependências pendentes, caso o teu colega ainda não os tenha corrigido.

**Cria primeiro o&#x20;**`SensorResource`**. A seguir, vamos implementar as Exceptions, tal como fizeste no projeto Academics.**
