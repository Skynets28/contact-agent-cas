# Current Architecture

## Resumen

El backend actual es una aplicacion Spring Boot Java 21 para el agente consultivo CAS. Expone APIs para iniciar conversaciones, enviar mensajes, consultar historial, capturar leads desde chat, capturar leads desde formulario directo, enviar correos y persistir datos en PostgreSQL.

## Estructura actual

- `config`: propiedades de limites, privacidad, LLM y notificaciones.
- `conversation`: controller, services, mapper, entidades JPA, repositories y DTOs de conversacion mezclados en un mismo paquete.
- `lead`: controller, services, entidades, repositories y DTOs de leads mezclados.
- `llm`: gateway HTTP, prompt factory, parser, orquestador y modelos internos en un solo paquete.
- `notification`: envio de correo con Spring Mail.
- `privacy`: hashing de IP y user-agent.
- `ratelimit`: validacion de limites por IP y sesion.
- `shared`: enums de negocio y respuesta/error API.

## Flujos actuales

Crear conversacion: `AgentController` delega en `ConversationService`, valida rate limit, crea `AgentConversation`, guarda saludo inicial como `AgentMessage` y responde DTO.

Enviar mensaje: `ConversationService` valida sesion, estado, expiracion, rate limit y limite de mensajes. Guarda mensaje de usuario, invoca `AgentOrchestratorService`, persiste respuesta y actualiza estado.

Captura de lead desde chat: `ConversationService.captureContact` valida conversacion y usa `LeadService.createFromAgent`. Se crea lead, diagnostico, correos y cierre `LEAD_CAPTURED`.

Formulario directo: `ContactFormController` delega a `LeadService.createFromContactForm`, valida telefono/consentimiento, guarda lead y envia correos.

Correo: `NotificationService` usa `JavaMailSender` para correo interno y confirmacion al lead. Si falla no revierte el lead.

Rate limit: `RateLimitService` consulta conversaciones y mensajes por IP hash y sesion.

## Problemas encontrados

- Paquetes por feature existen, pero mezclan API, aplicacion, dominio e infraestructura.
- Enums transversales viven todos en `shared`, aunque varios pertenecen a conversacion o lead.
- Controllers tienen nombres genericos iniciales (`AgentController`, `ContactFormController`) menos claros.
- LLM mezcla cliente HTTP, prompt, parsing y orquestacion en el mismo paquete.
- Notificaciones dependen directamente de `JavaMailSender` en el unico servicio.
- `LeadService` concentra creacion desde formulario, creacion desde agente, diagnostico y notificacion.

## Riesgos de refactor

- Romper imports por movimiento de paquetes.
- Cambiar accidentalmente nombres de endpoints o contratos.
- Romper entidades JPA si se modifican nombres de tablas/columnas.
- Crear ciclos entre conversacion y lead.

## Candidatos a mover

- Controllers a `*.api.controller`.
- DTOs a `*.api.dto`.
- Services a `*.application.service`.
- Entidades y repositories JPA a `*.infrastructure.persistence`.
- Enums de conversacion a `conversation.domain.enums`.
- Enums de lead a `lead.domain.enums`.
- LLM client a `llm.infrastructure.client`.
- Modelos LLM a `llm.domain.model`.
- Errores API a `shared.error`.

## Clases con demasiada responsabilidad

- `ConversationService`: coordina conversacion, cierre, aplicacion de resultado LLM y captura de contacto.
- `LeadService`: crea leads de dos fuentes, crea diagnostico y dispara notificaciones.
- `NotificationService`: contiene armado de correos y envio tecnico.
