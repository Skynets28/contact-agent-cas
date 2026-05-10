# Architecture

## Proposito

El backend CAS Contact Agent convierte conversaciones consultivas y formularios directos en leads comerciales. Controla persistencia, limites, LLM, correo y respuestas estandar para el frontend.

## Arquitectura general

La aplicacion usa un monolito modular por feature. Cada modulo separa API, servicios de aplicacion, dominio e infraestructura cuando aplica.

## Modulos

- `conversation`: API y casos de uso del agente conversacional.
- `lead`: captura de leads desde chat y formulario directo.
- `llm`: orquestacion, prompt, parsing y cliente OpenAI Responses API.
- `notification`: correos a ventas y confirmacion al lead.
- `ratelimit`: limites por IP, sesion y mensajes.
- `privacy`: hash de IP y user-agent.
- `shared`: respuesta estandar y errores transversales.
- `config`: propiedades Spring tipadas.

## Reglas de dependencia

- Controllers en `api.controller` delegan a servicios.
- DTOs en `api.dto` no contienen logica de negocio.
- Servicios en `application.service` coordinan casos de uso.
- Entidades y repositories JPA viven en `infrastructure.persistence`.
- El LLM queda aislado detras de `LlmGatewayService`.
- Los errores publicos pasan por `GlobalExceptionHandler`.

## Flujo general

Una request entra por controller, se valida con Bean Validation, se delega al servicio de aplicacion, se consultan repositorios/servicios externos si aplica y se responde con `ApiResponse`.

## Donde modificar

- Endpoints de agente: `conversation/api/controller`.
- Logica de conversacion: `conversation/application/service`.
- Persistencia conversacional: `conversation/infrastructure/persistence`.
- Leads y formulario: `lead/application/service`.
- Prompt o parser LLM: `llm/application/service`.
- Cliente OpenAI: `llm/infrastructure/client`.
- Correos: `notification/application/service`.
- Errores API: `shared/error`.
