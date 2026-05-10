# Agent Flow

## Inicio

El frontend llama `POST /api/agent/conversations` con `sessionId`. El backend valida rate limit, crea `agent_conversations`, guarda el saludo inicial en `agent_messages` y responde `COLLECTING_NEED`.

## Mensajes

El frontend envia mensajes a `POST /api/agent/conversations/{conversationId}/messages`. El backend valida sesion, estado, expiracion, limites por IP y limite de conversacion antes de llamar al orquestador.

## Diagnostico y clasificacion

`AgentOrchestratorService` intenta usar LLM si existe `LLM_API_KEY`. Si falla o no esta configurado, usa fallback deterministico. La respuesta actualiza estado, categoria, confianza, intencion de lead y si se debe pedir contacto.

## Solicitud de contacto

Desde el umbral de cierre o cuando el agente detecta intencion comercial, `contactRequired` puede quedar en `true`. El frontend debe mostrar formulario inline.

## Captura de lead

El frontend llama `POST /api/agent/conversations/{conversationId}/contact`. El backend crea lead `AGENT`, crea `lead_diagnoses`, envia correos y cierra la conversacion como `LEAD_CAPTURED`.

## Limites y expiracion

- Conversacion activa por sesion: 1.
- Conversaciones por IP por hora: 3.
- Mensajes por IP por hora: 60.
- Mensajes por conversacion: 20.
- Inactividad: 30 minutos.

Si una conversacion expira o se cierra, no acepta nuevos mensajes.
