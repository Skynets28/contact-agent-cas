# Refactor Summary

## Estado final

- Build: OK
- Tests: OK
- Endpoints principales: No verificados manualmente en esta ejecucion
- Cambios funcionales: No intencionales

## Cambios realizados

- Se reorganizo el proyecto como monolito modular por feature.
- Se separaron controllers, DTOs, servicios, enums e infraestructura.
- Se movieron errores transversales a `shared.error`.
- Se renombraron controllers y servicio de notificacion para mayor claridad.
- Se mantuvieron endpoints, contratos publicos, migraciones y variables de entorno.

## Archivos movidos

- `conversation/*` a `conversation/api`, `conversation/application`, `conversation/domain`, `conversation/infrastructure`.
- `lead/*` a `lead/api`, `lead/application`, `lead/domain`, `lead/infrastructure`.
- `llm/*` a `llm/application`, `llm/domain`, `llm/infrastructure`.
- `notification/NotificationService` a `notification/application/service/LeadNotificationService`.
- `privacy/IpHashService` a `privacy/application/service`.
- `ratelimit/RateLimitService` a `ratelimit/application/service`.

## Clases renombradas

- `AgentController` -> `ConversationController`.
- `ContactFormController` -> `LeadController`.
- `NotificationService` -> `LeadNotificationService`.

## Paquetes creados

- `conversation.api.controller`
- `conversation.api.dto`
- `conversation.application.service`
- `conversation.domain.enums`
- `conversation.infrastructure.persistence`
- `lead.api.controller`
- `lead.api.dto`
- `lead.application.service`
- `lead.domain.enums`
- `lead.infrastructure.persistence`
- `llm.application.service`
- `llm.domain.model`
- `llm.infrastructure.client`
- `notification.application.service`
- `privacy.application.service`
- `ratelimit.application.service`
- `shared.error`

## Logica mantenida

- Crear y consultar conversaciones.
- Enviar mensajes.
- Capturar contacto desde chat.
- Crear leads desde formulario directo.
- Enviar correos.
- LLM con fallback.
- Rate limits existentes.
- Formato `ApiResponse`.

## Riesgos pendientes

- Pocos tests automatizados; solo existe smoke test basico.
- No se ejecuto validacion manual de endpoints en runtime durante esta pasada.
- `LeadService` y `ConversationService` siguen siendo servicios amplios.

## Deuda tecnica

- Agregar tests de integracion con PostgreSQL/Testcontainers.
- Registrar eventos reales en `rate_limit_events`.
- Separar armado de cuerpo de correo de envio SMTP si crece la complejidad.
- Usar JSON Schema estricto para respuestas LLM.

## Recomendaciones siguientes

1. Ejecutar pruebas manuales completas con Docker y app levantada.
2. Agregar tests de integracion para endpoints principales.
3. Configurar CORS final cuando exista dominio del frontend.
