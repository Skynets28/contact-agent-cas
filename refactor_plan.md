# Plan de refactor completo para Codex — CAS Contact Agent Backend

## Objetivo

Refactorizar completamente el backend `contact-agent-cas` para mejorar su arquitectura, legibilidad, mantenibilidad y documentación, sin cambiar el comportamiento funcional existente.

Este proyecto es un backend Spring Boot con Java 21 para el agente consultivo de CAS Infraestructura. El sistema permite:

- Crear conversaciones del agente.
- Enviar mensajes al agente.
- Consultar conversaciones.
- Capturar contacto desde el chat.
- Capturar leads desde formulario directo.
- Enviar notificaciones por correo.
- Persistir información en PostgreSQL.
- Aplicar límites de uso por conversación, sesión e IP.

El objetivo NO es agregar nuevas funcionalidades.  
El objetivo es reestructurar el proyecto para que sea más entendible y mantenible.

---

## Instrucción principal para Codex

Trabaja de forma completa hasta terminar el refactor.

No esperes confirmación del usuario entre fases.

Antes de hacer cambios grandes, documenta lo que encontraste y lo que vas a hacer, pero continúa trabajando hasta completar todas las fases.

Debes avanzar con criterio técnico, validando compilación y documentando cualquier decisión importante.

---

## Restricciones obligatorias

1. Mantener Java 21.
2. Mantener Spring Boot.
3. Mantener Maven.
4. No cambiar los endpoints públicos existentes.
5. No cambiar contratos de entrada/salida salvo que sea estrictamente necesario.
6. No cambiar la forma estándar de respuesta:

```json
{
  "success": true,
  "data": {},
  "error": null
}
```

7. No cambiar nombres de tablas.
8. No modificar migraciones Flyway existentes salvo que sea estrictamente necesario.
9. No cambiar variables de entorno existentes.
10. No agregar nuevas features.
11. No eliminar lógica existente sin justificarlo.
12. No introducir dependencias nuevas si no son necesarias.
13. No cambiar configuración de Docker Compose salvo que sea necesario para mantener compatibilidad.
14. No modificar reglas de negocio sin documentar el motivo.
15. El proyecto debe compilar al finalizar.

---

## Resultado esperado

Al finalizar, el proyecto debe tener:

1. Estructura de paquetes clara.
2. Separación por módulos funcionales.
3. Controllers separados de servicios.
4. DTOs separados de entidades.
5. Lógica de aplicación separada de infraestructura.
6. Entidades y repositorios organizados.
7. Integración LLM aislada.
8. Notificaciones aisladas.
9. Rate limit aislado.
10. Manejo de errores centralizado.
11. Documentación actualizada.
12. README actualizado si aplica.
13. Build exitoso.
14. Tests ejecutados o, si no existen suficientes, build validado con Maven.

---

## Arquitectura objetivo

Usar una arquitectura tipo **modular monolith por feature**.

No implementar Clean Architecture de forma excesiva.  
La arquitectura debe ser práctica, simple y entendible.

Estructura objetivo sugerida:

```text
com.cas.contact_agent_cas
├── ContactAgentCasApplication.java
├── config
├── shared
│   ├── api
│   ├── error
│   ├── validation
│   └── util
├── conversation
│   ├── api
│   │   ├── controller
│   │   └── dto
│   ├── application
│   │   └── service
│   ├── domain
│   │   ├── model
│   │   └── enums
│   └── infrastructure
│       └── persistence
├── lead
│   ├── api
│   │   ├── controller
│   │   └── dto
│   ├── application
│   │   └── service
│   ├── domain
│   │   ├── model
│   │   └── enums
│   └── infrastructure
│       └── persistence
├── llm
│   ├── application
│   │   └── service
│   ├── domain
│   │   └── model
│   └── infrastructure
│       └── client
├── notification
│   ├── application
│   │   └── service
│   └── infrastructure
│       └── mail
└── ratelimit
    ├── application
    │   └── service
    └── infrastructure
        └── persistence
```

Puedes ajustar esta estructura si encuentras una opción más coherente con el código existente, pero debes documentar la razón.

---

## Reglas de dependencia

Mantén estas reglas:

```text
api -> application -> domain
application -> infrastructure solo cuando sea necesario
infrastructure -> base de datos, correo, LLM, clientes externos
shared -> componentes transversales reutilizables
config -> configuración Spring
```

Reglas adicionales:

- Los controllers no deben contener lógica de negocio.
- Los DTOs no deben contener lógica de negocio.
- Las entidades JPA no deben exponerse directamente como respuesta pública si ya existen DTOs.
- Los servicios de aplicación deben coordinar casos de uso.
- La infraestructura debe encargarse de detalles técnicos: persistencia, correo, clientes externos, hashing, etc.
- Los enums de negocio deben vivir cerca del dominio correspondiente.
- Las excepciones y respuestas estándar deben estar centralizadas en `shared`.

---

# Fase 1 — Auditoría inicial

Antes de mover código, revisa el proyecto completo.

## Tareas

1. Identificar estructura actual de paquetes.
2. Identificar controllers.
3. Identificar services.
4. Identificar DTOs.
5. Identificar entidades JPA.
6. Identificar repositories.
7. Identificar configuración.
8. Identificar clientes externos.
9. Identificar lógica LLM.
10. Identificar lógica de correo.
11. Identificar lógica de rate limit.
12. Identificar manejo de errores.
13. Identificar validaciones.
14. Identificar tests existentes.
15. Identificar endpoints públicos.

## Crear documento

Crea:

```text
docs/architecture-current.md
```

Debe contener:

- Resumen del proyecto actual.
- Estructura actual de paquetes.
- Responsabilidad actual de cada paquete.
- Flujo actual de conversación.
- Flujo actual de captura de lead.
- Flujo actual de formulario directo.
- Flujo actual de correo.
- Flujo actual de rate limit.
- Problemas encontrados.
- Riesgos de refactor.
- Clases candidatas a moverse.
- Clases candidatas a renombrarse.
- Clases con demasiada responsabilidad.

---

# Fase 2 — Diseño objetivo

Crea:

```text
docs/architecture-target.md
```

Debe contener:

1. Arquitectura objetivo.
2. Estructura propuesta de paquetes.
3. Responsabilidad de cada módulo.
4. Reglas de dependencia.
5. Flujo esperado de conversación.
6. Flujo esperado de captura de lead.
7. Flujo esperado de formulario directo.
8. Flujo esperado de notificación.
9. Flujo esperado de rate limit.
10. Mapa de movimiento de clases.
11. Riesgos.
12. Validaciones que se harán.
13. Decisiones técnicas tomadas.

## Mapa de movimiento

Incluye una tabla como esta:

```md
| Clase actual | Paquete actual | Nuevo paquete | Motivo |
|---|---|---|---|
| ExampleController | ... | conversation.api.controller | Es parte de la API de conversación |
```

---

# Fase 3 — Crear estructura base

Crear los paquetes objetivo sin mover todavía toda la lógica.

## Tareas

1. Crear paquetes `shared`.
2. Crear paquetes `conversation`.
3. Crear paquetes `lead`.
4. Crear paquetes `llm`.
5. Crear paquetes `notification`.
6. Crear paquetes `ratelimit`.
7. Crear paquetes `config` si no existe o reorganizarlo.

Después de crear la estructura, compilar:

```bash
./mvnw -q -DskipTests package
```

Si falla, corregir antes de continuar.

---

# Fase 4 — Refactor de `shared`

Mover a `shared` todo lo transversal.

## Candidatos

- Response wrapper.
- Error response.
- Error codes.
- Global exception handler.
- Common validation classes.
- Request ID utilities.
- Clases utilitarias realmente genéricas.

## Estructura esperada

```text
shared
├── api
├── error
├── validation
└── util
```

## Reglas

- No mover lógica específica de conversación a `shared`.
- No mover lógica específica de leads a `shared`.
- No usar `shared` como basurero.
- Si una clase solo se usa en un módulo, dejarla en ese módulo.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 5 — Refactor de `conversation`

Organizar todo lo relacionado con conversaciones del agente.

## Debe incluir

- Controllers de conversación.
- DTOs de conversación.
- Services de conversación.
- Estados de conversación.
- Mensajes de conversación.
- Entidades de conversación.
- Repositories de conversación.
- Lógica para crear conversación.
- Lógica para enviar mensaje.
- Lógica para consultar conversación.
- Lógica para cerrar conversación.
- Lógica para determinar si se debe pedir contacto.

## Estructura esperada

```text
conversation
├── api
│   ├── controller
│   └── dto
├── application
│   └── service
├── domain
│   ├── model
│   └── enums
└── infrastructure
    └── persistence
```

## Reglas

- Controller solo recibe request, valida y delega.
- Service coordina caso de uso.
- Entidades JPA en infrastructure/persistence o domain/model según el estilo actual.
- Enums como `ConversationState` deben estar en `conversation.domain.enums` si solo aplican a conversaciones.
- DTOs públicos deben vivir en `conversation.api.dto`.
- No cambiar endpoints.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 6 — Refactor de `lead`

Organizar todo lo relacionado con leads.

## Debe incluir

- Controllers de leads.
- DTOs de leads.
- Services de lead.
- Entidades de lead.
- Repositories de lead.
- Estados de lead.
- Diagnósticos de lead.
- Captura de lead desde chat.
- Captura de lead desde formulario directo.

## Estructura esperada

```text
lead
├── api
│   ├── controller
│   └── dto
├── application
│   └── service
├── domain
│   ├── model
│   └── enums
└── infrastructure
    └── persistence
```

## Reglas

- El formulario directo y el lead desde chat pueden compartir servicio base si tiene sentido.
- No duplicar lógica de creación de lead.
- No cambiar campos requeridos.
- No cambiar contratos públicos.
- No cambiar nombres de tablas.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 7 — Refactor de `llm`

Organizar la integración con el modelo de lenguaje.

## Debe incluir

- Cliente LLM.
- Configuración del proveedor.
- Prompt o construcción de mensajes.
- Parsing de respuesta.
- Fallback cuando LLM está deshabilitado.
- Modelos internos de respuesta del agente.

## Estructura esperada

```text
llm
├── application
│   └── service
├── domain
│   └── model
└── infrastructure
    └── client
```

## Reglas

- El resto del sistema no debe depender directamente de detalles HTTP del proveedor LLM.
- Aislar base URL, API key, modelo y timeout.
- Mantener el comportamiento actual.
- No cambiar proveedor ni modelo salvo que ya esté configurado así.
- No agregar Spring AI si el proyecto actualmente no lo usa, salvo que se justifique explícitamente y sea necesario. En principio, no agregarlo.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 8 — Refactor de `notification`

Organizar el envío de correos.

## Debe incluir

- Servicio de notificación interna.
- Servicio de confirmación al usuario si existe.
- Templates de correo si existen.
- Configuración de remitente/destinatario.
- Adaptador de Java Mail.

## Estructura esperada

```text
notification
├── application
│   └── service
└── infrastructure
    └── mail
```

## Reglas

- La lógica de negocio no debe depender directamente de JavaMailSender.
- El envío de correo debe estar encapsulado.
- Mantener variables de entorno actuales.
- Mantener compatibilidad con Mailpit local.
- No cambiar contenido de correos salvo que sea necesario por refactor.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 9 — Refactor de `ratelimit`

Organizar la lógica de límites de uso.

## Debe incluir

- Validación de conversaciones por IP.
- Validación de mensajes por IP.
- Validación de conversación activa por sessionId.
- Validación de máximo de mensajes por conversación.
- Validación de expiración por inactividad.
- Hashing o anonimización de IP si existe.
- Configuración de límites.

## Estructura esperada

```text
ratelimit
├── application
│   └── service
└── infrastructure
    └── persistence
```

## Reglas

- La lógica de límites debe estar separada de controllers.
- La lógica de límites no debe estar mezclada con LLM.
- El servicio de conversación puede consultar `RateLimitService`.
- No cambiar los valores existentes de configuración.
- No cambiar las reglas de negocio existentes.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 10 — Refactor de `config`

Organizar configuración Spring.

## Debe incluir

- Properties de agente.
- Properties de LLM.
- Properties de CORS.
- Properties de notificaciones.
- Beans de configuración.
- Cualquier configuración global.

## Reglas

- Mantener compatibilidad con `application.yaml`.
- Mantener nombres de propiedades actuales.
- No romper variables de entorno.
- No mover configuración específica a módulos incorrectos si sigue siendo global.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 11 — Revisión de nombres

Revisar nombres de clases, métodos y paquetes.

## Buenos nombres esperados

- `ConversationController`
- `ConversationService`
- `CreateConversationService`
- `SendAgentMessageService`
- `CaptureConversationLeadService`
- `LeadController`
- `DirectLeadService`
- `LeadService`
- `LeadNotificationService`
- `LlmClient`
- `LlmAgentService`
- `RateLimitService`
- `GlobalExceptionHandler`

## Evitar nombres como

- `Manager`
- `Helper`
- `Processor`
- `Handler`, salvo para casos muy claros.
- `Utils`, salvo utilidades puras.

## Reglas

- No renombrar por estética solamente.
- Renombrar cuando mejore claridad real.
- Documentar renombres importantes.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 12 — Revisar transacciones

Revisar si los casos de uso críticos necesitan `@Transactional`.

## Revisar especialmente

- Crear conversación.
- Enviar mensaje.
- Capturar contacto desde chat.
- Crear lead desde formulario.
- Guardar diagnóstico.
- Cerrar conversación después de capturar lead.

## Reglas

- No agregar `@Transactional` sin entender el flujo.
- Agregarlo si hay múltiples escrituras relacionadas que deben ser atómicas.
- Documentar dónde se agregó y por qué.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 13 — Revisar errores y validaciones

Centralizar y ordenar manejo de errores.

## Revisar

- Validaciones con Bean Validation.
- Errores de entidad no encontrada.
- Errores de conversación cerrada.
- Errores por límite de mensajes.
- Errores por rate limit.
- Errores por conversación expirada.
- Errores de LLM.
- Errores de correo.
- Errores de validación del formulario.

## Reglas

- Mantener formato estándar de error.
- No exponer stack traces.
- Mantener mensajes entendibles para frontend.
- Separar error técnico de mensaje de usuario cuando aplique.

## Validación

Después del cambio:

```bash
./mvnw -q -DskipTests package
```

---

# Fase 14 — Documentación final

Crear o actualizar:

```text
docs/architecture.md
docs/agent-flow.md
docs/api-contracts.md
docs/local-development.md
docs/refactor-summary.md
```

## `docs/architecture.md`

Debe explicar:

1. Qué problema resuelve el backend.
2. Arquitectura general.
3. Módulos principales.
4. Responsabilidad de cada módulo.
5. Reglas de dependencia.
6. Flujo general de una request.
7. Dónde modificar cada tipo de funcionalidad.

## `docs/agent-flow.md`

Debe explicar:

1. Inicio de conversación.
2. Saludo inicial.
3. Envío de mensajes.
4. Clasificación de necesidad.
5. Diagnóstico.
6. Recomendación.
7. Solicitud de contacto.
8. Captura de lead.
9. Cierre de conversación.
10. Casos de límite o expiración.

## `docs/api-contracts.md`

Debe documentar:

1. Endpoints de conversación.
2. Endpoint de formulario directo.
3. Requests.
4. Responses.
5. Estados principales.
6. Errores relevantes.

## `docs/local-development.md`

Debe documentar:

1. Requisitos.
2. Variables de entorno.
3. Docker Compose.
4. PostgreSQL.
5. Mailpit.
6. Cómo correr backend.
7. Cómo ejecutar tests.
8. Cómo probar endpoints con curl.

## `docs/refactor-summary.md`

Debe documentar:

1. Qué se cambió.
2. Qué archivos se movieron.
3. Qué clases se renombraron.
4. Qué lógica se mantuvo igual.
5. Qué riesgos quedan.
6. Qué deuda técnica queda.
7. Próximos pasos recomendados.

---

# Fase 15 — Validación funcional manual

Después del refactor, validar manualmente los endpoints principales.

## 1. Levantar servicios

```bash
docker compose up -d
```

## 2. Levantar app

```bash
./mvnw spring-boot:run
```

## 3. Health check

```bash
curl http://localhost:8080/actuator/health
```

## 4. Crear conversación

```bash
curl -X POST http://localhost:8080/api/agent/conversations \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"anon-test-001"}'
```

## 5. Enviar mensaje

```bash
curl -X POST http://localhost:8080/api/agent/conversations/{conversationId}/messages \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId":"anon-test-001",
    "message":"Tengo mala señal WiFi en mi oficina"
  }'
```

## 6. Consultar conversación

```bash
curl "http://localhost:8080/api/agent/conversations/{conversationId}?sessionId=anon-test-001"
```

## 7. Capturar contacto desde chat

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

## 8. Capturar lead desde formulario directo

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

---

# Fase 16 — Validación técnica final

Ejecutar:

```bash
./mvnw clean test
```

Si falla por tests existentes, corregir.

Después ejecutar:

```bash
./mvnw clean package
```

Si no hay tests suficientes, como mínimo debe pasar:

```bash
./mvnw clean package -DskipTests
```

---

# Fase 17 — Reporte final

Al terminar, entregar un resumen final en consola o en `docs/refactor-summary.md` con:

```md
# Refactor Summary

## Estado final

- Build: OK / FAIL
- Tests: OK / FAIL / No suficientes tests
- Endpoints principales: Verificados / No verificados
- Cambios funcionales: Sí / No

## Cambios realizados

## Archivos movidos

## Clases renombradas

## Paquetes creados

## Riesgos pendientes

## Deuda técnica detectada

## Recomendaciones siguientes
```

---

# Reglas para evitar desviaciones

Codex debe seguir estas reglas durante todo el proceso:

1. No crear frontend.
2. No agregar autenticación.
3. No agregar WhatsApp.
4. No agregar dashboards.
5. No agregar admin panel.
6. No agregar CRM.
7. No cambiar Docker si no es necesario.
8. No cambiar base de datos si no es necesario.
9. No cambiar modelo LLM si no es necesario.
10. No cambiar endpoints.
11. No optimizar prematuramente.
12. No agregar patrones complejos innecesarios.
13. No introducir microservicios.
14. No cambiar a WebFlux.
15. No cambiar a Gradle.
16. No agregar Spring AI si no es necesario.
17. No agregar Redis en este refactor.
18. No crear nuevas features.
19. No borrar documentación existente.
20. No terminar si el proyecto no compila.

---

# Orden de trabajo resumido

```text
1. Auditar arquitectura actual
2. Documentar arquitectura actual
3. Diseñar arquitectura objetivo
4. Crear estructura base de paquetes
5. Refactorizar shared
6. Refactorizar conversation
7. Refactorizar lead
8. Refactorizar llm
9. Refactorizar notification
10. Refactorizar ratelimit
11. Refactorizar config
12. Revisar nombres
13. Revisar transacciones
14. Revisar errores y validaciones
15. Actualizar documentación
16. Probar endpoints principales
17. Ejecutar tests y build
18. Generar resumen final
```

---

# Criterios de éxito

El trabajo se considera terminado solo si:

1. El proyecto compila.
2. Los endpoints principales siguen funcionando.
3. La arquitectura está documentada.
4. La estructura de paquetes es clara.
5. La lógica está separada por responsabilidad.
6. No se introdujeron nuevas features.
7. No se rompieron contratos públicos.
8. Existe `docs/refactor-summary.md`.
9. El README sigue siendo válido o fue actualizado.
10. Se reportaron riesgos pendientes.

---

# Nota final para Codex

Prioriza claridad sobre sofisticación.

Este proyecto es un MVP que debe poder ser entendido y mantenido por un desarrollador backend que está aprendiendo arquitectura aplicada con Spring Boot.

No busques una arquitectura perfecta. Busca una arquitectura clara, práctica y estable.
