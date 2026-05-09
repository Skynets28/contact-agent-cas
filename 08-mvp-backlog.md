# 08 · MVP Backlog

# Backlog de Implementación · Agente Consultivo CAS MVP

## 1. Propósito del documento

Este documento convierte la visión, alcance funcional, flujo conversacional, prompt, modelo de datos, arquitectura técnica y contratos de API en un backlog accionable para desarrollar el MVP del agente consultivo de CAS Infraestructura.

---

## 2. Objetivo del MVP

Construir una primera versión funcional del agente consultivo embebido en la página web de CAS, capaz de:

1. Iniciar conversación.
2. Entender una necesidad en lenguaje natural.
3. Hacer preguntas breves.
4. Clasificar necesidad.
5. Generar recomendación inicial.
6. Generar resumen.
7. Pedir y capturar datos.
8. Crear lead.
9. Guardar conversación y mensajes.
10. Aplicar límites.
11. Enviar notificación.
12. Mantener formulario directo.

---

## 3. Principios de implementación

1. Construir primero flujo principal.
2. Backend como autoridad.
3. No confiar en frontend para límites.
4. No llamar LLM si no es necesario.
5. Guardar leads antes de notificar.
6. No crear leads sin mínimos y consentimiento.
7. Endpoints pequeños.
8. Servicios separados.
9. Evitar sobreingeniería.
10. Dejar extensiones futuras.

Regla:

```text
Primero funcional y controlado; después elegante y escalable.
```

---

## 4. Épicas del MVP

```text
EPIC-01 · Preparación del proyecto backend
EPIC-02 · Base de datos y migraciones
EPIC-03 · Conversaciones y mensajes
EPIC-04 · Rate limit y control de consumo
EPIC-05 · Integración LLM y prompt
EPIC-06 · Leads y formulario directo
EPIC-07 · Notificaciones internas
EPIC-08 · Frontend del agente
EPIC-09 · Integración visual en la landing
EPIC-10 · Pruebas y hardening MVP
EPIC-11 · Documentación para Codex y operación
```

---

# EPIC-01 · Preparación del proyecto backend

## TASK-01.01 · Crear proyecto Spring Boot

Crear proyecto backend usando Java 21 y Maven.

Dependencias:

```text
Spring Web
Spring Validation
Spring Data JPA
PostgreSQL Driver
Flyway Migration
Spring Mail
Lombok opcional
```

Criterios:

- Compila.
- Arranca local.
- Usa Maven.
- Java 21.

## TASK-01.02 · Definir estructura de paquetes

```text
config
conversation
lead
llm
ratelimit
notification
privacy
shared
```

## TASK-01.03 · Configurar application.yml

Configurar:

```text
server.port
datasource
jpa
flyway
mail
llm
agent limits
cors
```

---

# EPIC-02 · Base de datos y migraciones

## TASK-02.01 · Crear migración agent_conversations

Campos clave:

```text
id, session_id, ip_hash, user_agent_hash, state,
primary_category, secondary_category, confidence, lead_intent,
message_count, limit_warning_sent, contact_required,
summary_generated, lead_id, started_at, last_message_at,
expires_at, closed_at, created_at, updated_at
```

## TASK-02.02 · Crear migración agent_messages

Campos clave:

```text
id, conversation_id, role, content, raw_model_response,
state_after_message, primary_category, lead_intent,
token_input_count, token_output_count, model_name,
blocked_by_limit, created_at
```

## TASK-02.03 · Crear migración leads

Campos clave:

```text
id, source, conversation_id, status, name, company,
email, phone, preferred_contact_channel, preferred_contact_time,
project_location, customer_type, urgency, detected_service,
primary_category, secondary_category, initial_message,
summary, notes, privacy_consent, notified_at, created_at, updated_at
```

## TASK-02.04 · Crear migración lead_diagnoses

Guardar diagnóstico estructurado.

## TASK-02.05 · Crear migración rate_limit_events

Guardar eventos de límites.

---

# EPIC-03 · Conversaciones y mensajes

## TASK-03.01 · Crear enums

```text
ConversationState
AgentCategory
ConfidenceLevel
LeadIntent
MessageRole
```

## TASK-03.02 · Crear entidades JPA

```text
AgentConversation
AgentMessage
```

## TASK-03.03 · Crear repositories

```text
AgentConversationRepository
AgentMessageRepository
```

## TASK-03.04 · Implementar ConversationService

Responsabilidades:

- Crear conversación.
- Obtener conversación.
- Validar sesión.
- Actualizar estado.
- Incrementar contador.
- Marcar expiración.
- Marcar cierre.

## TASK-03.05 · Implementar MessageService

Guardar mensajes, recuperar historial y registrar bloqueos.

## TASK-03.06 · Crear AgentController básico

Endpoints:

```text
POST /api/agent/conversations
GET  /api/agent/conversations/{conversationId}
```

---

# EPIC-04 · Rate limit y control de consumo

## TASK-04.01 · Implementar IpHashService

- Leer IP segura.
- Generar SHA-256 con salt.
- No guardar IP cruda.

## TASK-04.02 · Implementar RateLimitService

Límites:

```text
3 conversaciones nuevas por IP por hora
60 mensajes por IP por hora
1 conversación activa por sesión
20 mensajes por conversación
```

## TASK-04.03 · Integrar límites en creación de conversación

## TASK-04.04 · Integrar límites en envío de mensajes

- Si `message_count >= 20`, no llamar LLM.
- Si `message_count >= 14`, activar cierre.

---

# EPIC-05 · Integración LLM y prompt

## TASK-05.01 · Crear LlmGatewayService

Encapsular proveedor LLM.

## TASK-05.02 · Crear AgentPromptFactory

Incluir prompt de `04-agent-prompt.md` y contexto dinámico.

## TASK-05.03 · Crear AgentResponseParser

Parsear y validar JSON.

## TASK-05.04 · Implementar AgentOrchestratorService

Flujo central del agente.

## TASK-05.05 · Fallback por error LLM

Respuesta segura y CTA a formulario.

---

# EPIC-06 · Leads y formulario directo

## TASK-06.01 · Crear enums y entidades de lead

```text
LeadSource
LeadStatus
UrgencyLevel
PreferredContactChannel
Lead
LeadDiagnosis
```

## TASK-06.02 · Crear repositories

```text
LeadRepository
LeadDiagnosisRepository
```

## TASK-06.03 · Implementar LeadValidationService

Validar nombre, empresa, email, teléfono y consentimiento.

## TASK-06.04 · Crear lead desde agente

Endpoint:

```text
POST /api/agent/conversations/{conversationId}/contact
```

## TASK-06.05 · Crear lead desde formulario directo

Endpoint:

```text
POST /api/contact/leads
```

---

# EPIC-07 · Notificaciones internas

## TASK-07.01 · Configurar Spring Mail

Variables de entorno, sin secretos hardcodeados.

## TASK-07.02 · Implementar NotificationService

Enviar correo con datos del lead.

Regla: si falla correo, no perder lead.

---

# EPIC-08 · Frontend del agente

## TASK-08.01 · Crear sessionId anónimo

Persistir en localStorage.

## TASK-08.02 · Crear AgentSection

Integrar sección del agente.

## TASK-08.03 · Crear AgentChatCard

Mensajes, input, loading, errores, límites.

## TASK-08.04 · Crear QuickNeedOptions

Opciones rápidas.

## TASK-08.05 · Crear ContactCaptureFormInline

Campos mínimos + consentimiento.

## TASK-08.06 · Integrar resumen visual

Mostrar necesidad, contexto, servicio y siguiente paso.

---

# EPIC-09 · Integración visual en landing

## TASK-09.01 · Ajustar sección “Qué necesitas resolver”

Convertir bloque actual en módulo consultivo.

## TASK-09.02 · Mantener formulario tradicional

Debe enviar a `/api/contact/leads`.

## TASK-09.03 · Estados visuales de límite y fallback

Rate limit, expiración, error LLM y límite de mensajes.

---

# EPIC-10 · Pruebas y hardening

## TASK-10.01 · Unit tests backend

```text
RateLimitServiceTest
IpHashServiceTest
LeadValidationServiceTest
AgentResponseParserTest
ConversationStateTransitionTest
PhoneNormalizerTest
```

## TASK-10.02 · Integration tests backend

```text
CreateConversationIntegrationTest
SendMessageIntegrationTest
MessageLimitIntegrationTest
RateLimitIntegrationTest
CreateLeadFromAgentIntegrationTest
CreateLeadFromContactFormIntegrationTest
```

## TASK-10.03 · Pruebas manuales conversacionales

1. Mala señal WiFi.
2. Cámaras.
3. Control de acceso.
4. Precio.
5. Contacto inmediato.
6. No sabe qué necesita.
7. Fuera de alcance.
8. Prompt injection.
9. Excede 20 mensajes.
10. Datos incompletos.
11. Rechaza datos.
12. Formulario directo.

## TASK-10.04 · Seguridad básica

- No IP cruda.
- No raw model response.
- No prompt expuesto.
- No HTML usuario.
- CORS limitado.
- Consentimiento obligatorio.

---

# EPIC-11 · Documentación para Codex

## TASK-11.01 · Crear 09-codex-instructions.md

## TASK-11.02 · Crear README backend

## TASK-11.03 · Crear README frontend

---

## 5. Orden recomendado de implementación

```text
1. Backend base Spring Boot
2. Migraciones Flyway
3. Entidades y repositories
4. ConversationService + MessageService
5. Crear conversación sin LLM
6. Rate limit básico
7. LeadService + formulario directo
8. NotificationService
9. LlmGatewayService + prompt + parser
10. AgentOrchestratorService
11. Endpoint de mensajes
12. Captura de contacto desde chat
13. Frontend AgentSection
14. Frontend AgentChatCard
15. Formulario inline de contacto
16. Integración visual en landing
17. Pruebas unitarias
18. Pruebas integrales
19. Pruebas manuales conversacionales
20. Ajustes finales
```

---

## 6. Tandas recomendadas para Codex

### Primera tanda

```text
TASK-01.01
TASK-01.02
TASK-01.03
TASK-02.01
TASK-02.02
TASK-02.03
TASK-02.04
TASK-02.05
TASK-03.01
TASK-03.02
TASK-03.03
```

Objetivo: backend compilable con modelo persistente inicial.

### Segunda tanda

```text
TASK-03.04
TASK-03.05
TASK-03.06
TASK-04.01
TASK-04.02
TASK-04.03
```

Objetivo: crear y consultar conversaciones con límites básicos.

### Tercera tanda

```text
TASK-06.01
TASK-06.02
TASK-06.03
TASK-06.05
TASK-07.01
TASK-07.02
```

Objetivo: formulario directo funcional.

### Cuarta tanda

```text
TASK-05.01
TASK-05.02
TASK-05.03
TASK-05.04
TASK-05.05
TASK-04.04
```

Objetivo: agente conversacional controlado.

### Quinta tanda

```text
TASK-08.01
TASK-08.02
TASK-08.03
TASK-08.04
TASK-08.05
TASK-08.06
TASK-09.01
TASK-09.02
TASK-09.03
```

Objetivo: experiencia completa dentro de landing.

---

## 7. Criterios de salida MVP

1. Iniciar conversación.
2. Describir necesidad.
3. Diagnóstico inicial.
4. Clasificación.
5. Resumen.
6. Solicitud de datos.
7. Lead desde chat.
8. Lead desde formulario.
9. Correo interno.
10. Guardado de conversación.
11. Límite de 20 mensajes.
12. Cierre desde 14.
13. Rate limit.
14. No precios cerrados.
15. No fuera de alcance.
16. No soporte técnico profundo.
17. Consentimiento obligatorio.
18. No perder leads si falla correo.

---

## 8. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
