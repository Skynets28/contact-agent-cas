# Target Architecture

## Arquitectura objetivo

La aplicacion queda como monolito modular por feature. Cada modulo separa API, aplicacion, dominio e infraestructura sin introducir complejidad adicional ni cambiar comportamiento.

## Estructura propuesta

```text
com.cas.contact_agent_cas
├── config
├── shared
│   ├── api
│   └── error
├── conversation
│   ├── api.controller
│   ├── api.dto
│   ├── application.service
│   ├── domain.enums
│   └── infrastructure.persistence
├── lead
│   ├── api.controller
│   ├── api.dto
│   ├── application.service
│   ├── domain.enums
│   └── infrastructure.persistence
├── llm
│   ├── application.service
│   ├── domain.model
│   └── infrastructure.client
├── notification
│   └── application.service
├── privacy
│   └── application.service
└── ratelimit
    └── application.service
```

## Reglas de dependencia

- `api` delega en `application`.
- `application` coordina casos de uso.
- `infrastructure` contiene JPA, HTTP externo o correo.
- `domain.enums` contiene vocabulario de negocio.
- `shared` solo conserva respuesta API y errores transversales.

## Flujos esperados

Conversacion: controller recibe request, service valida reglas, persistence guarda conversacion/mensajes, LLM orquesta respuesta si esta configurado.

Lead desde chat: conversation service valida y delega a lead service. Lead service guarda lead/diagnostico y dispara notificaciones.

Formulario directo: lead controller delega a lead service, que valida, persiste y notifica.

Notificacion: lead service solo invoca servicio de notificacion; fallas de mail no revierten el lead.

Rate limit: conversation service invoca rate limit service antes de crear conversaciones o enviar mensajes.

## Mapa de movimiento

| Clase actual | Paquete actual | Nuevo paquete | Motivo |
|---|---|---|---|
| AgentController | conversation | conversation.api.controller.ConversationController | API publica de conversaciones |
| ConversationService | conversation | conversation.application.service | Caso de uso conversacional |
| MessageService | conversation | conversation.application.service | Servicio de mensajes |
| ConversationMapper | conversation | conversation.application.service | Mapeo de respuesta |
| AgentConversation | conversation | conversation.infrastructure.persistence | Entidad JPA |
| AgentMessage | conversation | conversation.infrastructure.persistence | Entidad JPA |
| AgentConversationRepository | conversation | conversation.infrastructure.persistence | Repositorio JPA |
| AgentMessageRepository | conversation | conversation.infrastructure.persistence | Repositorio JPA |
| ContactFormController | lead | lead.api.controller.LeadController | API de leads |
| LeadService | lead | lead.application.service | Caso de uso de leads |
| LeadValidationService | lead | lead.application.service | Validacion de leads |
| Lead | lead | lead.infrastructure.persistence | Entidad JPA |
| LeadDiagnosis | lead | lead.infrastructure.persistence | Entidad JPA |
| LeadRepository | lead | lead.infrastructure.persistence | Repositorio JPA |
| LeadDiagnosisRepository | lead | lead.infrastructure.persistence | Repositorio JPA |
| LlmGatewayService | llm | llm.infrastructure.client | Cliente HTTP externo |
| AgentOrchestratorService | llm | llm.application.service | Orquestacion de respuesta |
| AgentPromptFactory | llm | llm.application.service | Construccion de prompt |
| AgentResponseParser | llm | llm.application.service | Parsing de respuesta |
| NotificationService | notification | notification.application.service | Servicio de notificacion |
| IpHashService | privacy | privacy.application.service | Anonimizacion de cliente |
| RateLimitService | ratelimit | ratelimit.application.service | Reglas de limite |

## Decisiones tecnicas

- No se cambian endpoints ni contratos.
- No se agregan dependencias.
- Se conservan migraciones y nombres de tablas.
- Se aceptan dependencias desde `lead` hacia enums de conversacion para categorias detectadas porque el lead almacena resultado del diagnostico conversacional.

## Validaciones

- Compilacion Maven tras el movimiento.
- `./mvnw test` al final.
- Revisión de endpoints documentados.
