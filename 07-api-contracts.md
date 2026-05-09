# 07 · API Contracts

# Contratos de API · Agente Consultivo CAS MVP

## 1. Propósito del documento

Este documento define los contratos de API para el MVP del agente consultivo de CAS Infraestructura.

Especifica endpoints, requests, responses, códigos de error, validaciones, estados, DTOs y reglas para frontend/backend.

---

## 2. Principios generales

1. Respuestas JSON consistentes.
2. Validaciones claras desde backend.
3. Errores controlados.
4. No exponer stacktraces.
5. No confiar en frontend.
6. No llamar LLM con límites activos.
7. No crear leads sin mínimos y consentimiento.
8. Separar conversación y formulario directo.
9. Usar UUIDs.
10. Mantener compatibilidad futura.

---

## 3. Base path

```text
/api/agent
/api/contact
```

Endpoints:

```text
POST /api/agent/conversations
GET  /api/agent/conversations/{conversationId}
POST /api/agent/conversations/{conversationId}/messages
POST /api/agent/conversations/{conversationId}/contact
POST /api/contact/leads
```

---

## 4. Formato estándar

Respuesta exitosa:

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

Error:

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Hay campos inválidos o incompletos.",
    "details": [
      {
        "field": "email",
        "message": "El correo electrónico no tiene un formato válido."
      }
    ],
    "requestId": "req_abc123"
  }
}
```

---

## 5. Enumeraciones compartidas

### ConversationState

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

### AgentCategory

```text
NETWORK_IMPROVEMENT
PHONE_COMMUNICATIONS
SECURITY_ACCESS_CCTV
INFRASTRUCTURE_ORDER
INTEGRAL_PROJECT
UNCLEAR
OUT_OF_SCOPE
```

### Otros

```text
LeadIntent: LOW, MEDIUM, HIGH
ConfidenceLevel: LOW, MEDIUM, HIGH
LeadSource: AGENT, CONTACT_FORM
LeadStatus: NEW, QUALIFIED_BY_AGENT, CONTACT_PENDING, CONTACTED, DISCARDED
UrgencyLevel: LOW, MEDIUM, HIGH
PreferredContactChannel: PHONE, WHATSAPP, EMAIL, ANY
```

---

## 6. POST /api/agent/conversations

Crea conversación. No llama al LLM.

Request:

```json
{
  "sessionId": "anon_8f4f7b0d-cc31-4b72-9a4c-596c083f67d1"
}
```

Response 201:

```json
{
  "success": true,
  "data": {
    "conversationId": "4bcb13f8-bf64-4eb2-9e63-b3dd95d59df3",
    "state": "COLLECTING_NEED",
    "message": "Hola, soy el asistente de CAS. Cuéntame qué necesitas resolver en tu red, comunicaciones o seguridad, y te ayudo a identificar la solución más adecuada.",
    "messageCount": 1,
    "expiresAt": "2026-05-05T18:30:00Z",
    "conversationClosed": false
  },
  "error": null
}
```

Errores:

| HTTP | Código |
|---:|---|
| 400 | `VALIDATION_ERROR` |
| 409 | `ACTIVE_CONVERSATION_EXISTS` |
| 429 | `RATE_LIMIT_REACHED` |
| 500 | `INTERNAL_ERROR` |

---

## 7. GET /api/agent/conversations/{conversationId}

Query:

```text
?sessionId=anon_...
```

Response:

```json
{
  "success": true,
  "data": {
    "conversationId": "uuid",
    "state": "DIAGNOSING",
    "primaryCategory": "NETWORK_IMPROVEMENT",
    "secondaryCategory": null,
    "leadIntent": "MEDIUM",
    "messageCount": 6,
    "expiresAt": "2026-05-05T18:30:00Z",
    "conversationClosed": false,
    "contactRequired": false,
    "summaryGenerated": false,
    "messages": []
  },
  "error": null
}
```

Reglas:

- No retornar `raw_model_response`.
- Si expiró, actualizar estado y responder expirada.

Errores:

```text
VALIDATION_ERROR
SESSION_MISMATCH
CONVERSATION_NOT_FOUND
CONVERSATION_EXPIRED
```

---

## 8. POST /api/agent/conversations/{conversationId}/messages

Request:

```json
{
  "sessionId": "anon_8f4f7b0d-cc31-4b72-9a4c-596c083f67d1",
  "message": "Tengo mala señal WiFi en mi oficina."
}
```

Validación:

- `sessionId`: requerido, max 120.
- `message`: requerido, max 1000.

Response diagnóstico:

```json
{
  "success": true,
  "data": {
    "conversationId": "uuid",
    "reply": "Entiendo. Suena relacionado con mejora de red y cobertura WiFi. Para orientarte mejor, ¿cuántas personas se conectan aproximadamente y en cuántas áreas o pisos tienen problemas?",
    "state": "DIAGNOSING",
    "primaryCategory": "NETWORK_IMPROVEMENT",
    "secondaryCategory": null,
    "confidence": "MEDIUM",
    "leadIntent": "LOW",
    "messageCount": 3,
    "shouldRequestContact": false,
    "requestedFields": [],
    "summary": null,
    "limitWarning": false,
    "conversationClosed": false
  },
  "error": null
}
```

Response contacto:

```json
{
  "success": true,
  "data": {
    "conversationId": "uuid",
    "reply": "Resumen del caso:\n- Necesidad principal: mejorar cobertura WiFi y estabilidad de red.\n- Contexto: oficina de dos pisos con aproximadamente 35 usuarios.\n- Servicio sugerido: redes y cableado estructurado.\n- Siguiente paso recomendado: revisión técnica para validar cobertura, cableado y puntos de acceso.\n\nCon este resumen, un especialista de CAS puede revisar tu caso con más precisión. ¿Me compartes tu nombre, empresa, teléfono y correo?",
    "state": "CONTACT_REQUESTED",
    "primaryCategory": "NETWORK_IMPROVEMENT",
    "secondaryCategory": "INFRASTRUCTURE_ORDER",
    "confidence": "HIGH",
    "leadIntent": "HIGH",
    "messageCount": 8,
    "shouldRequestContact": true,
    "requestedFields": ["name", "company", "phone", "email"],
    "summary": {
      "mainNeed": "Mejorar cobertura WiFi y estabilidad de red",
      "context": "Oficina de dos pisos con aproximadamente 35 usuarios",
      "suggestedService": "Redes y cableado estructurado",
      "recommendedNextStep": "Revisión técnica para validar cobertura, cableado y puntos de acceso"
    },
    "limitWarning": false,
    "conversationClosed": false
  },
  "error": null
}
```

Errores:

```text
VALIDATION_ERROR
SESSION_MISMATCH
CONVERSATION_NOT_FOUND
CONVERSATION_CLOSED
CONVERSATION_EXPIRED
RATE_LIMIT_REACHED
MESSAGE_LIMIT_REACHED
LLM_PROVIDER_ERROR
INTERNAL_ERROR
```

---

## 9. POST /api/agent/conversations/{conversationId}/contact

Crea lead desde chat.

Request:

```json
{
  "sessionId": "anon_8f4f7b0d-cc31-4b72-9a4c-596c083f67d1",
  "name": "Juan Pérez",
  "company": "Grupo Roma",
  "email": "juan@gruporoma.com",
  "phone": "5512345678",
  "preferredContactChannel": "WHATSAPP",
  "preferredContactTime": "Por la mañana",
  "projectLocation": "CDMX",
  "customerType": "Oficina",
  "urgency": "MEDIUM",
  "privacyConsent": true
}
```

Response 201:

```json
{
  "success": true,
  "data": {
    "leadId": "bbfcd7f3-3559-47a1-8f24-933caa1b0cb4",
    "conversationId": "4bcb13f8-bf64-4eb2-9e63-b3dd95d59df3",
    "state": "LEAD_CAPTURED",
    "leadStatus": "QUALIFIED_BY_AGENT",
    "reply": "Listo, registré tu solicitud. CAS podrá revisar el resumen del caso y contactarte para continuar con el diagnóstico.",
    "conversationClosed": true
  },
  "error": null
}
```

Errores:

```text
VALIDATION_ERROR
PRIVACY_CONSENT_REQUIRED
SESSION_MISMATCH
CONVERSATION_NOT_FOUND
LEAD_ALREADY_CREATED
CONVERSATION_EXPIRED
INTERNAL_ERROR
```

---

## 10. POST /api/contact/leads

Formulario directo. No llama al LLM.

Request:

```json
{
  "name": "María López",
  "company": "Colegio del Valle",
  "email": "maria@colegiodelvalle.edu.mx",
  "phone": "5511223344",
  "serviceInterest": "Control de acceso y videovigilancia",
  "message": "Necesitamos cotizar cámaras para acceso principal y pasillos.",
  "preferredContactChannel": "EMAIL",
  "preferredContactTime": "Después de las 10am",
  "projectLocation": "CDMX",
  "customerType": "Escuela",
  "urgency": "LOW",
  "privacyConsent": true
}
```

Response 201:

```json
{
  "success": true,
  "data": {
    "leadId": "aac2515b-8e93-4dd6-ad8e-56bdf2a4ca65",
    "status": "NEW",
    "reply": "Recibimos tu solicitud. CAS podrá contactarte para revisar tu proyecto."
  },
  "error": null
}
```

Mapeo:

| serviceInterest | primaryCategory |
|---|---|
| Telefonía IP y comunicaciones | `PHONE_COMMUNICATIONS` |
| Redes y cableado estructurado | `NETWORK_IMPROVEMENT` |
| Control de acceso y videovigilancia | `SECURITY_ACCESS_CCTV` |
| Proyecto integral | `INTEGRAL_PROJECT` |
| No estoy seguro todavía | `UNCLEAR` |

---

## 11. DTOs sugeridos

```java
public record CreateConversationRequest(
    @NotBlank @Size(max = 120) String sessionId
) {}

public record SendAgentMessageRequest(
    @NotBlank @Size(max = 120) String sessionId,
    @NotBlank @Size(max = 1000) String message
) {}

public record AgentSummaryDto(
    String mainNeed,
    String context,
    String suggestedService,
    String recommendedNextStep
) {}
```

Contact request:

```java
public record CaptureAgentContactRequest(
    @NotBlank @Size(max = 120) String sessionId,
    @NotBlank @Size(max = 160) String name,
    @NotBlank @Size(max = 180) String company,
    @NotBlank @Email @Size(max = 180) String email,
    @NotBlank @Size(max = 50) String phone,
    PreferredContactChannel preferredContactChannel,
    @Size(max = 120) String preferredContactTime,
    @Size(max = 180) String projectLocation,
    @Size(max = 80) String customerType,
    UrgencyLevel urgency,
    @AssertTrue Boolean privacyConsent
) {}
```

---

## 12. Normalización de teléfono

Proceso:

1. Remover espacios.
2. Remover guiones.
3. Remover paréntesis.
4. Remover `+` solo para validación de longitud si aplica.
5. Verificar 10 a 15 dígitos.

---

## 13. Códigos de error estándar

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

## 14. Reglas frontend

1. Generar `sessionId` en localStorage.
2. Crear conversación al activar módulo.
3. No crear múltiples conversaciones activas.
4. Mostrar mensaje inicial.
5. Enviar mensajes con `conversationId` y `sessionId`.
6. Deshabilitar input si `conversationClosed = true`.
7. Mostrar formulario inline si `shouldRequestContact = true`.
8. Mostrar resumen si existe.
9. Mostrar CTA al formulario directo si hay límite/error.
10. No renderizar HTML.

---

## 15. Reglas backend

1. Validar requests.
2. Validar sessionId.
3. Validar rate limit antes de LLM.
4. Validar límite de mensajes antes de LLM.
5. Guardar mensajes.
6. Parsear JSON del LLM.
7. Aplicar reglas duras.
8. No crear leads sin consentimiento.
9. No crear leads incompletos.
10. No exponer raw model response.

---

## 16. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
