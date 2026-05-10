# Local Development

## Requisitos

- Java 21.
- Docker Compose.
- Maven Wrapper incluido.

## Servicios locales

```bash
docker compose up -d
```

- PostgreSQL: `localhost:5432`
- Mailpit SMTP: `localhost:1025`
- Mailpit UI: `http://localhost:8025`

## Backend

```bash
./mvnw spring-boot:run
```

Health check:

```bash
curl http://localhost:8080/actuator/health
```

## Variables utiles

LLM:

```bash
export LLM_API_KEY="..."
export LLM_MODEL="gpt-5.4-mini"
```

SMTP real:

```bash
export MAIL_HOST="smtp.proveedor.com"
export MAIL_PORT="587"
export MAIL_USERNAME="usuario"
export MAIL_PASSWORD="password"
export MAIL_SMTP_AUTH="true"
export MAIL_SMTP_STARTTLS_ENABLE="true"
```

## Tests y build

```bash
./mvnw test
./mvnw clean package
```

## Prueba rapida

Crear conversacion:

```bash
curl -X POST http://localhost:8080/api/agent/conversations \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"anon-test-001"}'
```

Crear lead directo:

```bash
curl -X POST http://localhost:8080/api/contact/leads \
  -H "Content-Type: application/json" \
  -d '{"name":"Maria Lopez","company":"Colegio del Valle","email":"maria@example.com","phone":"55 1122 3344","privacyConsent":true}'
```
