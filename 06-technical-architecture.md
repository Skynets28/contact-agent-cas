# 06 · Technical Architecture

# Arquitectura Técnica del Agente Consultivo CAS · MVP

## 1. Propósito del documento

Este documento define la arquitectura técnica del agente consultivo de CAS Infraestructura para el MVP.

Debe servir como referencia para backend Spring Boot, frontend React, PostgreSQL, LLM, rate limiting, captura de leads, notificaciones y trabajo asistido con Codex.

---

## 2. Objetivo técnico del MVP

Construir un módulo de agente embebido en la página web de CAS que permita:

1. Iniciar conversación desde frontend.
2. Enviar mensajes al backend.
3. Validar límites antes de llamar al LLM.
4. Generar respuestas consultivas.
5. Clasificar necesidad.
6. Generar resumen.
7. Capturar contacto.
8. Guardar conversación, mensajes y lead.
9. Enviar notificación por correo.
10. Mantener formulario tradicional.

---

## 3. Stack recomendado

### Frontend

```text
React
Vite
Tailwind CSS
Framer Motion opcional
Fetch API o Axios
```

### Backend

```text
Java 21
Spring Boot
Spring Web
Spring Validation
Spring Data JPA
Spring Mail
PostgreSQL Driver
Flyway
Maven
```

### Base de datos

```text
PostgreSQL
```

### IA / LLM

```text
OpenAI API o proveedor compatible
```

Encapsular detrás de un gateway propio.

---

## 4. Vista general de arquitectura

```text
Usuario
  ↓
CAS Web Frontend React
  ↓ HTTPS
Nginx Reverse Proxy
  ↓
Spring Boot Backend
  ├── Agent Conversation API
  ├── Agent Orchestrator Service
  ├── LLM Gateway Service
  ├── Conversation Service
  ├── Lead Service
  ├── Rate Limit Service
  ├── Notification Service
  └── Persistence Layer
        ↓
     PostgreSQL

Spring Boot Backend
  ↓
LLM Provider API

Spring Boot Backend
  ↓
SMTP / Email Provider
```

---

## 5. Principio de responsabilidad

El backend gobierna el flujo.

### Backend controla

- Rate limit por IP.
- Rate limit por sesión.
- Límite de mensajes.
- Expiración de conversación.
- Estados válidos.
- Validación de contacto.
- Guardado.
- Creación de leads.
- Notificación.
- Errores.

### LLM ayuda con

- Redacción.
- Clasificación.
- Recomendación.
- Resumen.
- Extracción preliminar.

Regla:

```text
El LLM propone. El backend valida y ejecuta.
```

---

## 6. Componentes frontend

### AgentSection

Sección principal del módulo “Qué necesitas resolver”.

### AgentChatCard

Card visual del asistente con mensajes, input, loading, resumen, límites y formulario inline.

### QuickNeedOptions

Opciones rápidas:

```text
Me falla la red o el WiFi
Necesito mejorar comunicación
Quiero mejorar seguridad
Tengo infraestructura desordenada
Estoy abriendo o renovando una oficina
No estoy seguro
```

### ContactCaptureFormInline

Campos mínimos:

```text
Nombre
Empresa
Teléfono
Correo electrónico
Consentimiento de privacidad
```

### ContactFormSection

Formulario tradicional, separado del agente, que crea leads con `source = CONTACT_FORM`.

---

## 7. Componentes backend

### AgentController

Endpoints:

```text
POST /api/agent/conversations
GET  /api/agent/conversations/{conversationId}
POST /api/agent/conversations/{conversationId}/messages
POST /api/agent/conversations/{conversationId}/contact
```

### ContactFormController

Endpoint:

```text
POST /api/contact/leads
```

### AgentOrchestratorService

Servicio central:

1. Recibe mensaje.
2. Carga conversación.
3. Valida estado.
4. Verifica expiración.
5. Verifica límites.
6. Guarda mensaje del usuario.
7. Decide si llama LLM.
8. Construye prompt.
9. Invoca LLM.
10. Valida JSON.
11. Aplica reglas.
12. Guarda respuesta.
13. Actualiza conversación.
14. Crea lead si corresponde.
15. Retorna respuesta.

### ConversationService

Crear, obtener, actualizar estado, incrementar contador, marcar expiración y cierre.

### MessageService

Guardar mensajes, recuperar historial y registrar respuestas bloqueadas.

### RateLimitService

Validar:

```text
3 conversaciones nuevas por IP por hora
60 mensajes por IP por hora
1 conversación activa por sesión
20 mensajes por conversación
```

### LlmGatewayService

Encapsula proveedor LLM, timeouts, errores y respuesta normalizada.

### AgentResponseParser

Parsea JSON, valida campos, aplica defaults y fallback.

### LeadService

Crear lead desde agente o formulario, validar mínimos, asociar diagnóstico.

### NotificationService

Enviar correo interno. El lead no se pierde si falla el correo.

---

## 8. Flujo: iniciar conversación

Endpoint:

```http
POST /api/agent/conversations
```

Request:

```json
{
  "sessionId": "anon-session-id"
}
```

Proceso:

1. Leer IP.
2. Calcular `ip_hash`.
3. Validar rate limit.
4. Validar conversación activa.
5. Crear conversación.
6. `expires_at = now + 30 minutos`.
7. Retornar mensaje inicial.

No llama al LLM.

---

## 9. Flujo: enviar mensaje

Endpoint:

```http
POST /api/agent/conversations/{conversationId}/messages
```

Request:

```json
{
  "sessionId": "anon-session-id",
  "message": "Tengo mala señal WiFi en mi oficina."
}
```

Proceso:

1. Obtener conversación.
2. Validar sesión.
3. Validar no cerrada.
4. Validar no expirada.
5. Validar rate limit.
6. Validar límite de mensajes.
7. Guardar mensaje usuario.
8. Si `message_count >= 20`, no llamar LLM.
9. Si `message_count >= 14`, activar cierre.
10. Construir contexto.
11. Llamar LLM.
12. Parsear respuesta.
13. Aplicar reglas.
14. Guardar asistente.
15. Actualizar conversación.
16. Crear lead si corresponde.
17. Retornar response.

---

## 10. Flujo: contacto desde chat

Endpoint:

```http
POST /api/agent/conversations/{conversationId}/contact
```

Crea lead `source = AGENT`, marca conversación como `LEAD_CAPTURED` y `CLOSED`, y envía notificación.

---

## 11. Flujo: formulario directo

Endpoint:

```http
POST /api/contact/leads
```

No llama al LLM. Crea lead `source = CONTACT_FORM`.

---

## 12. Paquetes backend recomendados

```text
com.cas.infrastructure.agent
  ├── config
  ├── conversation
  │   ├── controller
  │   ├── service
  │   ├── repository
  │   ├── entity
  │   └── dto
  ├── lead
  ├── llm
  ├── ratelimit
  ├── notification
  ├── shared
  └── privacy
```

---

## 13. Entidades principales

```text
AgentConversation
AgentMessage
Lead
LeadDiagnosis
RateLimitEvent
```

Enums:

```text
ConversationState
LeadStatus
LeadSource
AgentCategory
ConfidenceLevel
LeadIntent
MessageRole
UrgencyLevel
PreferredContactChannel
RateLimitEventType
```

---

## 14. Prompt y contexto

Prompt fijo desde `04-agent-prompt.md`.

Contexto dinámico:

```json
{
  "messageCount": 8,
  "maxMessages": 20,
  "closingThreshold": 14,
  "currentState": "DIAGNOSING",
  "detectedCategory": "NETWORK_IMPROVEMENT",
  "leadIntent": "MEDIUM",
  "hasContactData": false,
  "shouldCloseSoon": false
}
```

Historial al LLM:

```text
Últimos 6 a 10 mensajes relevantes
Resumen acumulado si existe
Estado y categoría detectada
```

---

## 15. Control de tokens

Reglas:

1. Limitar mensaje usuario a 1,000 caracteres.
2. Limitar historial a 10 mensajes.
3. Usar JSON compacto.
4. No llamar LLM en mensaje inicial.
5. No llamar LLM con rate limit.
6. No llamar LLM al límite duro.
7. Cerrar desde 14 mensajes.

---

## 16. Rate limiting técnico

Identificación:

```text
session_id
ip_hash
```

IP desde:

```text
X-Forwarded-For
X-Real-IP
remoteAddr
```

Hash:

```text
SHA-256(ip + serverSalt)
```

Reglas:

```text
CONVERSATIONS_PER_IP_PER_HOUR = 3
MESSAGES_PER_IP_PER_HOUR = 60
ACTIVE_CONVERSATIONS_PER_SESSION = 1
MESSAGES_PER_CONVERSATION = 20
```

---

## 17. Seguridad

- Validar entrada.
- Escapar contenido en frontend.
- No renderizar HTML del usuario.
- Ignorar prompt injection.
- No pedir contraseñas.
- No pedir datos bancarios.
- Requerir consentimiento.
- No guardar IP cruda.

---

## 18. Manejo de errores

### Error LLM

Fallback:

> En este momento no pude procesar correctamente la conversación. Puedes dejar tus datos en el formulario de contacto y el equipo de CAS revisará tu solicitud.

### JSON inválido

Reintento máximo 1 si se decide. Si falla, fallback controlado.

### Error correo

Guardar lead primero, intentar correo después. Si falla, no llenar `notified_at`.

---

## 19. Variables de entorno

```text
DATABASE_URL
DATABASE_USERNAME
DATABASE_PASSWORD

LLM_PROVIDER
LLM_API_KEY
LLM_MODEL
LLM_TIMEOUT_SECONDS

MAIL_HOST
MAIL_PORT
MAIL_USERNAME
MAIL_PASSWORD
MAIL_FROM
MAIL_TO

AGENT_MAX_MESSAGES_PER_CONVERSATION
AGENT_CLOSING_THRESHOLD_MESSAGES
AGENT_MAX_CONVERSATIONS_PER_IP_PER_HOUR
AGENT_MAX_MESSAGES_PER_IP_PER_HOUR
AGENT_CONVERSATION_TTL_MINUTES
AGENT_SESSION_TTL_HOURS
AGENT_IP_HASH_SALT

APP_CORS_ALLOWED_ORIGINS
```

---

## 20. Migraciones Flyway

```text
V1__create_agent_conversations.sql
V2__create_agent_messages.sql
V3__create_leads.sql
V4__create_lead_diagnoses.sql
V5__create_rate_limit_events.sql
V6__create_indexes.sql
```

---

## 21. Pruebas mínimas

Unit tests:

```text
RateLimitServiceTest
AgentResponseParserTest
LeadValidationTest
ConversationStateTransitionTest
IpHashServiceTest
```

Integration tests:

```text
CreateConversationIntegrationTest
SendMessageIntegrationTest
CreateLeadFromAgentIntegrationTest
CreateLeadFromContactFormIntegrationTest
RateLimitIntegrationTest
MessageLimitIntegrationTest
```

---

## 22. Decisiones MVP

1. Mensaje inicial estático.
2. Backend valida límites antes del LLM.
3. LLM responde JSON.
4. Frontend muestra `reply`.
5. Conversación ideal: 6 a 10 mensajes.
6. Cierre desde 14.
7. Bloqueo desde 20.
8. No leads sin consentimiento.
9. No leads parciales.
10. Formulario y agente usan `leads`.
11. Notificación por correo.
12. No panel, calendario, WhatsApp ni CRM en MVP.

---

## 23. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
