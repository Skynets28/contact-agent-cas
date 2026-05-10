# API Contracts

## Respuesta estandar

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

## Crear conversacion

`POST /api/agent/conversations`

```json
{
  "sessionId": "anon-test-001"
}
```

Devuelve `conversationId`, estado, saludo inicial, contador y expiracion.

## Consultar conversacion

`GET /api/agent/conversations/{conversationId}?sessionId=anon-test-001`

Devuelve estado, categorias, historial, contador, expiracion y flags de cierre/contacto.

## Enviar mensaje

`POST /api/agent/conversations/{conversationId}/messages`

```json
{
  "sessionId": "anon-test-001",
  "message": "Tengo mala señal WiFi en mi oficina"
}
```

Devuelve `reply`, estado actualizado, categorias, historial y flags.

## Capturar contacto desde chat

`POST /api/agent/conversations/{conversationId}/contact`

```json
{
  "sessionId": "anon-test-001",
  "name": "Juan Perez",
  "company": "Grupo Roma",
  "email": "juan@gruporoma.com",
  "phone": "55 1234 5678",
  "preferredContactChannel": "WHATSAPP",
  "preferredContactTime": "Por la mañana",
  "projectLocation": "CDMX",
  "customerType": "Oficina",
  "urgency": "MEDIUM",
  "privacyConsent": true
}
```

Devuelve `leadId`, `conversationId`, `state = LEAD_CAPTURED`, estado del lead y mensaje final.

## Formulario directo

`POST /api/contact/leads`

```json
{
  "name": "Maria Lopez",
  "company": "Colegio del Valle",
  "email": "maria@colegiodelvalle.edu.mx",
  "phone": "55 1122 3344",
  "serviceInterest": "Control de acceso y videovigilancia",
  "message": "Necesitamos cotizar camaras.",
  "preferredContactChannel": "EMAIL",
  "privacyConsent": true
}
```

## Errores relevantes

- `VALIDATION_ERROR`
- `SESSION_MISMATCH`
- `CONVERSATION_NOT_FOUND`
- `CONVERSATION_CLOSED`
- `CONVERSATION_EXPIRED`
- `ACTIVE_CONVERSATION_EXISTS`
- `RATE_LIMIT_REACHED`
- `MESSAGE_LIMIT_REACHED`
- `LEAD_ALREADY_CREATED`
- `INTERNAL_ERROR`
