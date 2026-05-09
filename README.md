# CAS Contact Agent Backend

Backend Spring Boot para el MVP del agente consultivo de CAS Infraestructura. Expone servicios para conversaciones del agente, captura de leads desde chat, formulario directo, notificaciones por correo y persistencia en PostgreSQL.

## Requisitos

- Java 21
- Docker y Docker Compose
- Maven Wrapper incluido (`./mvnw`)

## Ejecucion local

Levanta PostgreSQL y Mailpit:

```bash
docker compose up -d
```

Arranca la app:

```bash
./mvnw spring-boot:run
```

Servicios locales:

- API: `http://localhost:8080`
- Mailpit UI: `http://localhost:8025`
- PostgreSQL: `localhost:5432`

## Variables principales

Defaults locales ya vienen en `application.yaml`. Para LLM real:

```bash
export LLM_API_KEY="tu_api_key"
export LLM_MODEL="gpt-5.4-mini"
```

Para SMTP real:

```bash
export MAIL_HOST="smtp.proveedor.com"
export MAIL_PORT="587"
export MAIL_USERNAME="usuario"
export MAIL_PASSWORD="password"
export MAIL_SMTP_AUTH="true"
export MAIL_SMTP_STARTTLS_ENABLE="true"
export LEAD_NOTIFICATIONS_TO="ventas@casinfraestructura.com"
export LEAD_NOTIFICATIONS_FROM="no-reply@casinfraestructura.com"
export LEAD_CONFIRMATION_FROM="no-reply@casinfraestructura.com"
```

## Formato de respuesta

Todas las respuestas usan:

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

Errores:

```json
{
  "success": false,
  "data": null,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Hay campos invalidos o incompletos.",
    "details": [],
    "requestId": "req_uuid"
  }
}
```

## Flujo del agente desde frontend

### 1. Crear conversacion

Genera y conserva `sessionId` en `localStorage`.

```bash
curl -X POST http://localhost:8080/api/agent/conversations \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"anon-test-001"}'
```

Respuesta: guarda `data.conversationId`. El backend devuelve el saludo inicial y no llama al LLM.

### 2. Enviar mensajes

```bash
curl -X POST http://localhost:8080/api/agent/conversations/{conversationId}/messages \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId":"anon-test-001",
    "message":"Tengo mala señal WiFi en mi oficina"
  }'
```

El frontend debe renderizar `data.reply`, revisar `data.shouldRequestContact`/`data.contactRequired` y mostrar el formulario inline cuando aplique.

### 3. Consultar conversacion

```bash
curl "http://localhost:8080/api/agent/conversations/{conversationId}?sessionId=anon-test-001"
```

Usalo para recuperar historial, estado, expiracion, categorias y cierre.

### 4. Capturar contacto desde chat

```bash
curl -X POST http://localhost:8080/api/agent/conversations/{conversationId}/contact \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId":"anon-test-001",
    "name":"Juan Perez",
    "company":"Grupo Roma",
    "email":"juan@gruporoma.com",
    "phone":"55 1234 5678",
    "preferredContactChannel":"WHATSAPP",
    "preferredContactTime":"Por la mañana",
    "projectLocation":"CDMX",
    "customerType":"Oficina",
    "urgency":"MEDIUM",
    "privacyConsent":true
  }'
```

Esto crea `lead`, crea `lead_diagnoses`, cierra la conversacion como `LEAD_CAPTURED` y envia correos.

## Formulario directo

Usalo cuando el usuario no quiera conversar con el agente.

```bash
curl -X POST http://localhost:8080/api/contact/leads \
  -H "Content-Type: application/json" \
  -d '{
    "name":"Maria Lopez",
    "company":"Colegio del Valle",
    "email":"maria@colegiodelvalle.edu.mx",
    "phone":"55 1122 3344",
    "serviceInterest":"Control de acceso y videovigilancia",
    "message":"Necesitamos cotizar camaras para acceso principal y pasillos.",
    "preferredContactChannel":"EMAIL",
    "preferredContactTime":"Despues de las 10am",
    "projectLocation":"CDMX",
    "customerType":"Escuela",
    "urgency":"LOW",
    "privacyConsent":true
  }'
```

## Reglas para frontend

- No crear multiples conversaciones activas por `sessionId`.
- Deshabilitar input si `conversationClosed = true`.
- Mostrar formulario inline si `contactRequired = true`.
- No renderizar HTML del usuario.
- Mostrar CTA al formulario directo ante errores `RATE_LIMIT_REACHED`, `MESSAGE_LIMIT_REACHED` o `CONVERSATION_EXPIRED`.
- Guardar solo `sessionId` en `localStorage`; no guardar datos personales.

## Comandos utiles

```bash
./mvnw test
./mvnw spring-boot:run
docker compose up -d
docker compose down
```
