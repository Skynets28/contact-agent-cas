# Backend Implementation Summary

## Objetivo

Se construyo el backend MVP del agente consultivo CAS para convertir necesidades de infraestructura en leads comerciales accionables. El backend gobierna flujo, limites, persistencia, notificaciones y conexion LLM.

## Stack usado

- Java 21
- Spring Boot
- Spring Web
- Spring Validation
- Spring Data JPA
- Flyway
- PostgreSQL
- Spring Mail
- OpenAI Responses API mediante gateway propio
- Docker Compose para PostgreSQL y Mailpit

## Persistencia

Se creo una migracion Flyway inicial con:

- `agent_conversations`: estado, sesion anonima, hash de IP, categorias, contador, expiracion y lead asociado.
- `agent_messages`: historial completo de usuario/asistente, respuesta cruda del modelo y modelo usado.
- `leads`: leads desde agente o formulario directo.
- `lead_diagnoses`: diagnostico asociado al lead del agente.
- `rate_limit_events`: tabla preparada para eventos de limite.

No se guarda IP cruda. Se calcula hash SHA-256 con salt configurable.

## Conversaciones

El backend permite:

- Crear conversacion con mensaje inicial sin LLM.
- Consultar estado e historial.
- Enviar mensajes.
- Validar sesion.
- Expirar por inactividad.
- Bloquear conversaciones cerradas.
- Aplicar limites de mensajes y rate limit.
- Cerrar conversacion al capturar contacto.

Estados principales usados: `COLLECTING_NEED`, `DIAGNOSING`, `SERVICE_IDENTIFIED`, `CONTACT_REQUESTED`, `LEAD_CAPTURED`, `CONVERSATION_EXPIRED`, `MESSAGE_LIMIT_REACHED`.

## LLM

Se implemento una integracion configurable con OpenAI Responses API:

- `LlmGatewayService`: llama a `/v1/responses`.
- `AgentPromptFactory`: genera prompt CAS y contexto dinamico.
- `AgentResponseParser`: parsea JSON del modelo.
- `AgentOrchestratorService`: decide respuesta del turno.

Si no hay `LLM_API_KEY`, si falla el proveedor o si el JSON es invalido, el sistema usa fallback deterministico. Esto permite probar localmente sin gastar tokens y mantiene estable el flujo.

Modelo default: `gpt-5.4-mini`, configurable por `LLM_MODEL`.

## Leads

Hay dos entradas:

- Formulario directo: `POST /api/contact/leads`, crea lead con `source = CONTACT_FORM`.
- Chat del agente: `POST /api/agent/conversations/{id}/contact`, crea lead con `source = AGENT`, estado `QUALIFIED_BY_AGENT`, diagnostico asociado y cierre de conversacion.

Validaciones:

- Nombre, empresa, correo y telefono requeridos.
- Consentimiento obligatorio.
- Telefono normalizado y validado entre 10 y 15 digitos.
- Email validado con Bean Validation.

## Notificaciones

Se envia correo interno a ventas y confirmacion al lead mediante Spring Mail. En local se usa Mailpit:

- SMTP: `localhost:1025`
- UI: `http://localhost:8025`

El lead siempre se guarda antes de notificar. Si el correo falla, no se revierte la creacion del lead. `notifiedAt` solo se actualiza cuando el correo interno a ventas se envio correctamente.

## Configuracion importante

Variables LLM:

```bash
LLM_ENABLED=true
LLM_PROVIDER=openai
LLM_BASE_URL=https://api.openai.com/v1
LLM_MODEL=gpt-5.4-mini
LLM_API_KEY=...
LLM_TIMEOUT_SECONDS=20
LLM_MAX_OUTPUT_TOKENS=900
```

Variables SMTP:

```bash
MAIL_HOST
MAIL_PORT
MAIL_USERNAME
MAIL_PASSWORD
MAIL_SMTP_AUTH
MAIL_SMTP_STARTTLS_ENABLE
LEAD_NOTIFICATIONS_FROM
LEAD_NOTIFICATIONS_TO
LEAD_CONFIRMATION_FROM
```

## Pendientes recomendados

- Agregar CORS especifico para el frontend final.
- Registrar eventos reales en `rate_limit_events`.
- Endurecer Structured Outputs con JSON Schema estricto.
- Agregar tests de integracion con PostgreSQL/Testcontainers.
- Mejorar `summary` del LLM para cumplir el contrato completo de frontend.
