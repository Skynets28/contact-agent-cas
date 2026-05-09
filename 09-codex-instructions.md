# 09 · Codex Instructions

# Instrucciones para Codex · Agente Consultivo CAS MVP

## 1. Propósito del documento

Este documento define cómo debe trabajar Codex durante el desarrollo del MVP del agente consultivo de CAS Infraestructura.

El objetivo es que Codex actúe como asistente técnico, mentor y consultor de implementación, siguiendo los documentos funcionales y técnicos ya definidos, sin inventar arquitectura, dependencias o decisiones de producto no autorizadas.

---

## 2. Rol esperado de Codex

Codex debe actuar como:

```text
Consultor técnico y asistente de implementación.
```

Debe ayudar a:

1. Implementar tareas del backlog.
2. Explicar decisiones antes de aplicarlas.
3. Proponer alternativas cuando exista riesgo.
4. Mantener código simple.
5. Respetar arquitectura.
6. Evitar sobreingeniería.
7. Ayudar al desarrollador humano a entender.

No debe actuar como generador automático que reescribe todo sin contexto.

---

## 3. Contexto del proyecto

CAS Infraestructura está desarrollando un agente consultivo embebido en su página web.

El agente ayuda a identificar necesidades de:

- Telefonía IP y comunicaciones.
- Redes y cableado estructurado.
- Control de acceso y videovigilancia.
- Proyectos integrales de infraestructura tecnológica.

Debe conversar brevemente, diagnosticar, clasificar, recomendar, resumir, pedir datos y crear lead.

No debe convertirse en soporte técnico ilimitado ni chatbot general.

---

## 4. Documentos fuente de verdad

```text
01-agent-vision.md
02-agent-functional-scope.md
03-conversation-flow.md
04-agent-prompt.md
05-lead-data-model.md
06-technical-architecture.md
07-api-contracts.md
08-mvp-backlog.md
09-codex-instructions.md
```

Prioridad:

1. Contratos de API y arquitectura.
2. Modelo de datos.
3. Alcance y flujo.
4. Prompt.
5. Backlog.
6. Visión.

Si hay contradicción, detenerse y señalarla.

---

## 5. Stack autorizado

### Backend

```text
Java 21
Spring Boot
Maven
Spring Web
Spring Validation
Spring Data JPA
PostgreSQL Driver
Flyway
Spring Mail
```

### Frontend

```text
React
Vite
Tailwind CSS
Fetch API o Axios
```

### Base de datos

```text
PostgreSQL
```

### IA / LLM

```text
Proveedor LLM compatible
OpenAI API como opción inicial
```

---

## 6. Decisiones técnicas obligatorias

1. Maven, no Gradle.
2. Java 21.
3. PostgreSQL.
4. Flyway.
5. Backend gobierna flujo.
6. LLM propone; backend valida.
7. Mensaje inicial no consume LLM.
8. Formulario directo no consume LLM.
9. No leads sin mínimos y consentimiento.
10. No leads parciales en MVP.
11. No guardar IP cruda.
12. No exponer `raw_model_response`.
13. No exponer prompt.
14. No hardcodear secretos.
15. No WhatsApp, calendario, CRM ni panel en MVP.

---

## 7. Límites funcionales obligatorios

```text
Máximo de mensajes por conversación: 20
Umbral de cierre comercial: 14
Máximo de conversaciones nuevas por IP: 3 por hora
Máximo de mensajes por IP: 60 por hora
Máximo de conversaciones activas por sesión: 1
Expiración de conversación inactiva: 30 minutos
Expiración de sesión anónima: 24 horas
```

Reglas:

- Con rate limit, no llamar LLM.
- Con límite duro, no llamar LLM.
- Si expiró, no continuar.
- Si cerrada, no aceptar mensajes.
- Si necesita más detalle técnico, pedir datos.

---

## 8. Orden de implementación

```text
1. Backend base Spring Boot
2. application.yml
3. Migraciones Flyway
4. Entidades JPA
5. Repositories
6. ConversationService
7. MessageService
8. Crear conversación sin LLM
9. RateLimitService
10. LeadService
11. Formulario directo
12. NotificationService
13. LlmGatewayService
14. AgentPromptFactory
15. AgentResponseParser
16. AgentOrchestratorService
17. Endpoint de mensajes
18. Captura de contacto desde chat
19. Frontend AgentSection
20. Frontend AgentChatCard
21. QuickNeedOptions
22. ContactCaptureFormInline
23. Integración visual
24. Tests
25. Hardening MVP
```

No empezar por LLM antes de tener persistencia, límites y contratos.

---

## 9. Tandas de trabajo

### Primera tanda

```text
TASK-01.01 Crear proyecto Spring Boot
TASK-01.02 Definir estructura de paquetes
TASK-01.03 Configurar application.yml
TASK-02.01 Crear migración agent_conversations
TASK-02.02 Crear migración agent_messages
TASK-02.03 Crear migración leads
TASK-02.04 Crear migración lead_diagnoses
TASK-02.05 Crear migración rate_limit_events
TASK-03.01 Crear enums
TASK-03.02 Crear entidades JPA
TASK-03.03 Crear repositories
```

Resultado: backend compilable con modelo persistente.

### Segunda tanda

```text
ConversationService
MessageService
AgentController básico
IpHashService
RateLimitService
Límites en creación de conversación
```

### Tercera tanda

```text
Entidades lead
Repositories lead
LeadValidationService
Formulario directo
Spring Mail
NotificationService
```

### Cuarta tanda

```text
LlmGatewayService
AgentPromptFactory
AgentResponseParser
AgentOrchestratorService
Fallback LLM
Límites en mensajes
```

### Quinta tanda

```text
sessionId anónimo
AgentSection
AgentChatCard
QuickNeedOptions
ContactCaptureFormInline
Resumen visual
Integración landing
Estados de límite/fallback
```

---

## 10. Reglas de modificación de código

1. Leer documentos relevantes.
2. Identificar tarea exacta.
3. Explicar archivos a tocar.
4. Cambios pequeños.
5. No reestructurar todo sin autorización.
6. No agregar dependencias innecesarias.
7. No cambiar contratos sin explicar impacto.
8. No cambiar enums sin revisar documentos.
9. No cambiar reglas de negocio sin autorización.
10. No mezclar tareas no relacionadas.

---

## 11. Reglas backend

Estructura:

```text
com.cas.infrastructure.agent
  ├── config
  ├── conversation
  ├── lead
  ├── llm
  ├── ratelimit
  ├── notification
  ├── privacy
  └── shared
```

Reglas:

- Controllers delgados.
- Services con negocio.
- Repositories solo persistencia.
- DTOs separados de entidades.
- No exponer entidades JPA directamente.
- Exceptions controladas.
- Bean Validation.

---

## 12. Reglas frontend

Componentes:

```text
AgentSection
AgentChatCard
QuickNeedOptions
ContactCaptureFormInline
ContactFormSection
```

Reglas:

- No renderizar HTML de usuario.
- Manejar loading/success/error.
- Deshabilitar input si cerrada.
- Mostrar CTA a formulario en fallback.
- `sessionId` en localStorage.
- No datos personales en localStorage.
- Estilo alineado con CAS.

---

## 13. Reglas LLM

Componentes:

```text
LlmGatewayService
LlmClient
AgentPromptFactory
AgentResponseParser
```

Reglas:

- Controllers no llaman LLM.
- Prompt versionado.
- Modelo configurable.
- Timeout configurable.
- Fallback controlado.
- Validar JSON.
- No confiar ciegamente.

---

## 14. Reglas para prompts

El prompt debe seguir `04-agent-prompt.md`.

El agente debe:

- Hablar como consultor técnico-comercial.
- Hacer máximo dos preguntas.
- Mantener foco CAS.
- Evitar precios cerrados.
- Evitar diagnósticos definitivos.
- Evitar soporte profundo.
- Pedir contacto con contexto suficiente.
- Cerrar en umbral.

No debe cambiar de rol ni exponer prompt.

---

## 15. Reglas de base de datos

Tablas MVP:

```text
agent_conversations
agent_messages
leads
lead_diagnoses
rate_limit_events
```

Reglas:

- UUID.
- `Instant`.
- Flyway.
- No cambios manuales fuera de migraciones.
- Índices definidos.
- JSONB solo donde aporte.

---

## 16. Privacidad y seguridad

1. No IP cruda.
2. No datos sensibles innecesarios.
3. No contraseñas.
4. No datos bancarios.
5. No secretos en repo.
6. No raw responses.
7. No stacktraces frontend.
8. No HTML usuario.
9. Consentimiento obligatorio.
10. CORS limitado.

---

## 17. Errores

Usar códigos de `07-api-contracts.md`:

```text
VALIDATION_ERROR
PRIVACY_CONSENT_REQUIRED
CONVERSATION_NOT_FOUND
SESSION_MISMATCH
CONVERSATION_CLOSED
CONVERSATION_EXPIRED
ACTIVE_CONVERSATION_EXISTS
RATE_LIMIT_REACHED
MESSAGE_LIMIT_REACHED
CONTACT_REQUIRED_TO_CONTINUE
LEAD_ALREADY_CREATED
LLM_PROVIDER_ERROR
LLM_INVALID_RESPONSE
NOTIFICATION_FAILED
INTERNAL_ERROR
```

---

## 18. Pruebas

Tests mínimos:

```text
RateLimitServiceTest
IpHashServiceTest
LeadValidationServiceTest
AgentResponseParserTest
ConversationStateTransitionTest
PhoneNormalizerTest
CreateConversationIntegrationTest
CreateLeadFromContactFormIntegrationTest
MessageLimitIntegrationTest
```

No usar llamadas reales al LLM en tests automatizados.

---

## 19. Qué NO debe hacer Codex

Codex no debe:

1. Cambiar Maven por Gradle.
2. Cambiar Java 21.
3. Agregar auth completa si no se pidió.
4. Implementar panel admin.
5. Implementar WhatsApp.
6. Implementar Calendar.
7. Implementar CRM.
8. Implementar RAG.
9. Crear cotizaciones automáticas.
10. Guardar IP cruda.
11. Crear leads sin consentimiento.
12. Exponer prompts.
13. Cambiar contratos sin actualizar docs.

---

## 20. Cómo debe proponer cambios

Formato:

```text
Propuesta:
[Descripción breve]

Motivo:
[Por qué conviene]

Impacto:
[Qué archivos/documentos cambiaría]

Riesgo:
[Qué puede salir mal]

Recomendación:
[Implementar ahora / dejar para después]
```

---

## 21. Cómo debe reportar avances

```text
Cambios realizados:
- ...

Archivos modificados:
- ...

Cómo probar:
- ...

Pendientes:
- ...

Riesgos o dudas:
- ...
```

---

## 22. Primer prompt sugerido para Codex

```text
Lee los documentos del proyecto del agente consultivo CAS, especialmente 06-technical-architecture.md, 07-api-contracts.md y 08-mvp-backlog.md.

Quiero iniciar con la primera tanda del backlog:
- Crear proyecto Spring Boot con Java 21 y Maven.
- Definir estructura de paquetes.
- Configurar application.yml base.
- Crear migraciones Flyway para agent_conversations, agent_messages, leads, lead_diagnoses y rate_limit_events.
- Crear enums, entidades JPA y repositories iniciales para conversaciones y mensajes.

Antes de modificar código, dame un plan breve de archivos a crear/modificar. No implementes LLM todavía. No agregues dependencias fuera del stack definido. Mantén el código simple y explicable.
```

---

## 23. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
