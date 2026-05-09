# 05 · Lead Data Model

# Modelo de Datos para Leads y Conversaciones · Agente CAS MVP

## 1. Propósito del documento

Este documento define el modelo de datos inicial para el agente consultivo de CAS Infraestructura.

El objetivo es establecer qué información se debe guardar, cómo se relacionan las conversaciones con los leads, qué estados manejará el sistema y qué datos serán necesarios para notificación, seguimiento comercial y futuras mejoras.

---

## 2. Principio general del modelo

El sistema debe separar claramente dos conceptos:

1. **Conversación:** interacción entre el visitante y el agente.
2. **Lead:** solicitud comercial creada cuando el visitante deja datos de contacto suficientes.

No toda conversación genera un lead.

Una conversación puede terminar como:

- Lead capturado.
- Conversación abandonada.
- Conversación fuera de alcance.
- Conversación cerrada sin datos.
- Conversación bloqueada por límite de uso.

---

## 3. Entidades principales

```text
agent_conversations
agent_messages
leads
lead_diagnoses
rate_limit_events
```

Entidad opcional futura:

```text
lead_status_history
```

---

## 4. Relación entre entidades

```text
agent_conversations 1 ──── N agent_messages
agent_conversations 1 ──── 0..1 leads
leads               1 ──── 0..1 lead_diagnoses
```

---

## 5. Tabla: agent_conversations

Campos sugeridos:

| Campo | Tipo sugerido | Requerido | Descripción |
|---|---:|---:|---|
| `id` | UUID | Sí | Identificador único de conversación. |
| `session_id` | VARCHAR(120) | Sí | Identificador anónimo de sesión. |
| `ip_hash` | VARCHAR(128) | No | Hash de IP para rate limit sin guardar IP cruda. |
| `user_agent_hash` | VARCHAR(128) | No | Hash del user agent para señales de abuso. |
| `state` | VARCHAR(50) | Sí | Estado actual de la conversación. |
| `primary_category` | VARCHAR(80) | No | Categoría principal detectada. |
| `secondary_category` | VARCHAR(80) | No | Categoría secundaria detectada. |
| `confidence` | VARCHAR(20) | No | LOW, MEDIUM, HIGH. |
| `lead_intent` | VARCHAR(20) | No | LOW, MEDIUM, HIGH. |
| `message_count` | INT | Sí | Número total de mensajes. |
| `limit_warning_sent` | BOOLEAN | Sí | Si ya se activó advertencia de umbral. |
| `contact_required` | BOOLEAN | Sí | Si para continuar se requieren datos. |
| `summary_generated` | BOOLEAN | Sí | Si ya existe resumen. |
| `lead_id` | UUID | No | Referencia al lead si se creó. |
| `started_at` | TIMESTAMP | Sí | Inicio. |
| `last_message_at` | TIMESTAMP | Sí | Último mensaje. |
| `expires_at` | TIMESTAMP | Sí | Expiración por inactividad. |
| `closed_at` | TIMESTAMP | No | Cierre. |
| `created_at` | TIMESTAMP | Sí | Creación. |
| `updated_at` | TIMESTAMP | Sí | Actualización. |

Estados permitidos:

```text
STARTED
COLLECTING_NEED
DIAGNOSING
SERVICE_IDENTIFIED
SUMMARY_READY
CONTACT_REQUESTED
LEAD_CAPTURED
CLOSED
ABANDONED
OUT_OF_SCOPE
MESSAGE_LIMIT_REACHED
RATE_LIMIT_REACHED
CONVERSATION_EXPIRED
CONTACT_REQUIRED_TO_CONTINUE
```

Reglas:

- Si `message_count >= 14`, activar cierre.
- Si `message_count >= 20`, no llamar al LLM.
- Si supera `expires_at`, marcar `CONVERSATION_EXPIRED`.
- Una conversación cerrada no acepta nuevos mensajes.

---

## 6. Tabla: agent_messages

Campos sugeridos:

| Campo | Tipo sugerido | Requerido | Descripción |
|---|---:|---:|---|
| `id` | UUID | Sí | Identificador único. |
| `conversation_id` | UUID | Sí | Referencia a conversación. |
| `role` | VARCHAR(30) | Sí | USER, ASSISTANT, SYSTEM o TOOL. |
| `content` | TEXT | Sí | Contenido del mensaje. |
| `raw_model_response` | JSONB | No | Respuesta completa del modelo. |
| `state_after_message` | VARCHAR(50) | No | Estado posterior. |
| `primary_category` | VARCHAR(80) | No | Categoría del turno. |
| `lead_intent` | VARCHAR(20) | No | Intención del turno. |
| `token_input_count` | INT | No | Tokens entrada. |
| `token_output_count` | INT | No | Tokens salida. |
| `model_name` | VARCHAR(80) | No | Modelo usado. |
| `blocked_by_limit` | BOOLEAN | Sí | Si fue bloqueado por límite. |
| `created_at` | TIMESTAMP | Sí | Fecha/hora. |

Roles:

```text
USER
ASSISTANT
SYSTEM
TOOL
```

Reglas:

- Guardar mensaje del usuario antes de generar respuesta.
- Guardar respuesta del agente después de validarse.
- No exponer `raw_model_response` al frontend.

---

## 7. Tabla: leads

Representa una oportunidad comercial generada por agente o formulario.

Campos sugeridos:

| Campo | Tipo sugerido | Requerido | Descripción |
|---|---:|---:|---|
| `id` | UUID | Sí | Identificador único. |
| `source` | VARCHAR(50) | Sí | AGENT o CONTACT_FORM. |
| `conversation_id` | UUID | No | Referencia a conversación. |
| `status` | VARCHAR(50) | Sí | Estado comercial. |
| `name` | VARCHAR(160) | Sí | Nombre. |
| `company` | VARCHAR(180) | Sí | Empresa. |
| `email` | VARCHAR(180) | Sí | Correo. |
| `phone` | VARCHAR(50) | Sí | Teléfono. |
| `preferred_contact_channel` | VARCHAR(50) | No | Teléfono, WhatsApp, correo. |
| `preferred_contact_time` | VARCHAR(120) | No | Horario preferido. |
| `project_location` | VARCHAR(180) | No | Ubicación. |
| `customer_type` | VARCHAR(80) | No | PyME, corporativo, escuela, oficina. |
| `urgency` | VARCHAR(30) | No | LOW, MEDIUM, HIGH. |
| `detected_service` | VARCHAR(120) | No | Servicio recomendado. |
| `primary_category` | VARCHAR(80) | No | Categoría principal. |
| `secondary_category` | VARCHAR(80) | No | Categoría secundaria. |
| `initial_message` | TEXT | No | Mensaje inicial. |
| `summary` | TEXT | No | Resumen generado. |
| `notes` | TEXT | No | Notas internas. |
| `privacy_consent` | BOOLEAN | Sí | Consentimiento. |
| `notified_at` | TIMESTAMP | No | Notificación enviada. |
| `created_at` | TIMESTAMP | Sí | Creación. |
| `updated_at` | TIMESTAMP | Sí | Actualización. |

Fuentes:

```text
AGENT
CONTACT_FORM
```

Estados MVP:

```text
NEW
QUALIFIED_BY_AGENT
CONTACT_PENDING
CONTACTED
DISCARDED
```

Reglas:

- Lead completo requiere `name`, `company`, `email`, `phone` y `privacy_consent`.
- No manejar leads parciales en MVP.
- El formulario y el agente alimentan la misma tabla.

---

## 8. Tabla: lead_diagnoses

Campos:

| Campo | Tipo sugerido | Requerido |
|---|---:|---:|
| `id` | UUID | Sí |
| `lead_id` | UUID | Sí |
| `conversation_id` | UUID | No |
| `main_need` | TEXT | Sí |
| `context` | TEXT | No |
| `suggested_service` | VARCHAR(160) | No |
| `recommended_next_step` | TEXT | No |
| `detected_pain_points` | JSONB | No |
| `detected_requirements` | JSONB | No |
| `missing_information` | JSONB | No |
| `confidence` | VARCHAR(20) | No |
| `created_at` | TIMESTAMP | Sí |

---

## 9. Tabla: rate_limit_events

Campos:

| Campo | Tipo sugerido | Requerido |
|---|---:|---:|
| `id` | UUID | Sí |
| `session_id` | VARCHAR(120) | No |
| `ip_hash` | VARCHAR(128) | No |
| `conversation_id` | UUID | No |
| `event_type` | VARCHAR(80) | Sí |
| `limit_value` | INT | No |
| `actual_value` | INT | No |
| `window_seconds` | INT | No |
| `created_at` | TIMESTAMP | Sí |

Tipos:

```text
MESSAGE_LIMIT_REACHED
CONVERSATION_LIMIT_REACHED
IP_MESSAGE_LIMIT_REACHED
SESSION_ACTIVE_CONVERSATION_LIMIT_REACHED
CONVERSATION_EXPIRED
OUT_OF_SCOPE_LIMIT_REACHED
```

---

## 10. Datos mínimos para crear lead

```text
name
company
email
phone
privacy_consent
```

Si viene del agente, se recomienda tener al menos:

```text
summary
primary_category
detected_service
initial_message
```

---

## 11. Consentimiento y privacidad

Texto sugerido:

> Acepto que CAS Infraestructura use mis datos para contactarme sobre mi solicitud.

Reglas:

- No guardar lead completo sin consentimiento.
- No guardar información sensible innecesaria.
- No solicitar datos personales que no sean útiles.
- Evitar guardar IP cruda; usar hash.

---

## 12. Validaciones

- Email: formato válido.
- Teléfono: 10 a 15 dígitos después de limpiar espacios, guiones y paréntesis.
- Nombre: no vacío.
- Empresa: no vacía.
- Consentimiento: verdadero.

---

## 13. Ejemplo de lead del agente

```json
{
  "source": "AGENT",
  "status": "QUALIFIED_BY_AGENT",
  "name": "Juan Pérez",
  "company": "Grupo Roma",
  "email": "juan@gruporoma.com",
  "phone": "5512345678",
  "preferredContactChannel": "WhatsApp",
  "projectLocation": "CDMX",
  "customerType": "Oficina",
  "urgency": "MEDIUM",
  "detectedService": "Redes y cableado estructurado",
  "primaryCategory": "NETWORK_IMPROVEMENT",
  "secondaryCategory": "INFRASTRUCTURE_ORDER",
  "initialMessage": "Tengo mala señal WiFi en mi oficina.",
  "summary": "Cliente reporta mala señal WiFi en oficina de dos pisos con aproximadamente 35 usuarios. Requiere revisión de cobertura, estabilidad y posible optimización de cableado estructurado.",
  "privacyConsent": true
}
```

---

## 14. Notificación interna

Canal MVP:

```text
Correo electrónico
```

Contenido sugerido:

```text
Nuevo lead desde agente CAS

Nombre:
Empresa:
Teléfono:
Correo:
Canal preferido:
Ubicación:
Urgencia:
Servicio detectado:
Categoría:
Resumen:
Mensaje inicial:
Origen:
Fecha:
```

Regla: guardar lead primero, notificar después.

---

## 15. Consideraciones PostgreSQL

Tipos:

```text
UUID
VARCHAR
TEXT
BOOLEAN
TIMESTAMP
JSONB
```

Índices sugeridos:

```sql
CREATE INDEX idx_agent_conversations_session_id ON agent_conversations(session_id);
CREATE INDEX idx_agent_conversations_ip_hash ON agent_conversations(ip_hash);
CREATE INDEX idx_agent_conversations_state ON agent_conversations(state);
CREATE INDEX idx_agent_conversations_last_message_at ON agent_conversations(last_message_at);

CREATE INDEX idx_agent_messages_conversation_id ON agent_messages(conversation_id);
CREATE INDEX idx_agent_messages_created_at ON agent_messages(created_at);

CREATE INDEX idx_leads_source ON leads(source);
CREATE INDEX idx_leads_status ON leads(status);
CREATE INDEX idx_leads_created_at ON leads(created_at);
CREATE INDEX idx_leads_primary_category ON leads(primary_category);
CREATE INDEX idx_leads_email ON leads(email);
```

---

## 16. Decisiones MVP

1. Se usará PostgreSQL.
2. Se guardarán conversaciones y mensajes.
3. Se crearán leads solo con datos mínimos completos.
4. Se guardará diagnóstico estructurado cuando exista lead.
5. Se aplicará rate limit por IP hash y sesión.
6. Se evitará guardar IP cruda.
7. Formulario directo y agente alimentan `leads`.
8. Notificación inicial por correo.
9. No habrá panel administrativo.
10. No habrá CRM externo.

---

## 17. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
