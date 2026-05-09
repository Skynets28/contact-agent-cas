# 03 · Conversation Flow

# Flujo Conversacional del Agente Consultivo CAS · MVP

## 1. Propósito del documento

Este documento define el flujo conversacional del agente consultivo de CAS Infraestructura para el MVP.

El objetivo es establecer cómo debe avanzar una conversación desde el primer mensaje del usuario hasta alguno de sus cierres posibles:

1. Lead capturado.
2. Resumen generado y contacto sugerido.
3. Conversación cerrada sin lead.
4. Conversación cerrada por estar fuera de alcance.
5. Conversación limitada por consumo o rate limit.

---

## 2. Principio general del flujo

El agente debe seguir una conversación breve, consultiva y orientada a conversión.

```text
Bienvenida
→ Necesidad inicial
→ Preguntas de diagnóstico
→ Clasificación
→ Recomendación inicial
→ Resumen
→ Captura de datos
→ Confirmación
```

El agente debe ayudar primero, pero siempre avanzar hacia una acción clara.

---

## 3. Estados principales de conversación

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

---

## 4. Límites conversacionales del MVP

```text
Máximo de mensajes por conversación: 20 mensajes totales
Umbral de cierre: 14 mensajes totales
Máximo de conversaciones nuevas por IP: 3 por hora
Máximo de mensajes por IP: 60 por hora
Máximo de 1 conversación activa por sesión
Expiración por inactividad: 30 minutos
Expiración de sesión anónima: 24 horas
```

Estos límites deben aplicarse desde backend, no solo desde frontend.

---

## 5. Flujo principal feliz

### Paso 1: Bienvenida

Estado:

```text
STARTED → COLLECTING_NEED
```

Mensaje sugerido:

> Hola, soy el asistente de CAS. Cuéntame qué necesitas resolver en tu red, comunicaciones o seguridad, y te ayudo a identificar la solución más adecuada.

Reglas:

- No pedir datos todavía.
- No listar todos los servicios en exceso.
- No sonar como bot genérico.

---

### Paso 2: Captura de necesidad inicial

Estado:

```text
COLLECTING_NEED → DIAGNOSING
```

Ejemplos de entradas:

- “Tengo mala señal WiFi en mi oficina.”
- “Quiero instalar cámaras.”
- “Necesito control de acceso.”
- “Voy a abrir una oficina y necesito red, teléfonos y cámaras.”

Acción:

- Interpretar necesidad inicial.
- Detectar categoría probable o `UNCLEAR`.
- Hacer una o dos preguntas.

Ejemplo:

> Entiendo. Suena relacionado con mejora de red y cobertura WiFi. Para orientarte mejor, ¿es para una oficina, escuela, PyME o corporativo? ¿Y cuántas personas se conectan aproximadamente?

---

### Paso 3: Diagnóstico guiado

Preguntas por tipo de necesidad:

#### Red / WiFi / cableado

- ¿El problema es cobertura, velocidad, caídas o puntos sin conexión?
- ¿Cuántas personas o equipos se conectan normalmente?
- ¿En cuántos pisos o áreas se presenta el problema?
- ¿Ya tienen cableado estructurado o access points instalados?

#### Telefonía IP / comunicaciones

- ¿Necesitan comunicar una sola oficina o varias ubicaciones?
- ¿Actualmente tienen conmutador o telefonía tradicional?
- ¿Cuántas extensiones o usuarios telefónicos necesitan?
- ¿Buscan mejorar atención, comunicación interna o ambas?

#### CCTV / control de acceso

- ¿Qué áreas necesitan proteger o monitorear?
- ¿Buscan cámaras, control de acceso o ambos?
- ¿Cuántos accesos o puertas necesitan controlar?
- ¿Es para oficina, escuela, corporativo o PyME?

#### Infraestructura desordenada

- ¿El problema principal está en rack, cableado, canalización o fallas de red?
- ¿Tienen equipos etiquetados y organizados?
- ¿Buscan ordenar lo existente o renovar infraestructura?

#### Proyecto integral

- ¿Es una nueva oficina, remodelación o crecimiento?
- ¿Qué servicios necesitan incluir: red, telefonía, cámaras, acceso?
- ¿Tienen fecha objetivo para ponerlo en operación?

Regla: hacer entre 2 y 4 preguntas útiles antes de recomendar contacto.

---

### Paso 4: Clasificación de necesidad

Categorías:

```text
NETWORK_IMPROVEMENT
PHONE_COMMUNICATIONS
SECURITY_ACCESS_CCTV
INFRASTRUCTURE_ORDER
INTEGRAL_PROJECT
UNCLEAR
OUT_OF_SCOPE
```

Ejemplo:

```json
{
  "primaryCategory": "NETWORK_IMPROVEMENT",
  "secondaryCategory": "INFRASTRUCTURE_ORDER",
  "confidence": "MEDIUM"
}
```

---

### Paso 5: Recomendación inicial

Ejemplo:

> Por lo que me comentas, tu caso parece estar relacionado con redes y cableado estructurado. El problema de cobertura y estabilidad puede requerir revisar distribución de áreas, puntos de acceso actuales y estado del cableado.

Reglas:

- Orientativa, no definitiva.
- No dar precio cerrado.
- Preparar camino hacia contacto humano.

---

### Paso 6: Resumen del caso

Formato:

```text
Resumen del caso:
- Necesidad principal:
- Contexto:
- Servicio sugerido:
- Siguiente paso recomendado:
```

Ejemplo:

> Resumen del caso:
> - Necesidad principal: mejorar cobertura WiFi y estabilidad de red.
> - Contexto: oficina de dos pisos con alrededor de 35 usuarios.
> - Servicio sugerido: redes y cableado estructurado.
> - Siguiente paso recomendado: revisión técnica para validar cobertura, cableado y puntos de acceso.

---

### Paso 7: Captura de datos

Datos mínimos:

```text
Nombre
Empresa
Teléfono
Correo electrónico
```

Mensaje sugerido:

> Con este resumen, un especialista de CAS puede revisar tu caso con más precisión. ¿Me compartes tu nombre, empresa, teléfono y correo para que puedan contactarte?

---

### Paso 8: Confirmación final

Estado:

```text
CONTACT_REQUESTED → LEAD_CAPTURED → CLOSED
```

Mensaje sugerido:

> Listo, registré tu solicitud. CAS podrá revisar el resumen del caso y contactarte para continuar con el diagnóstico.

---

## 6. Flujos alternos

### Intención directa de contacto

Si el usuario dice “quiero que me contacten”, “necesito una cotización” o “quiero agendar una visita”:

```text
STARTED → CONTACT_REQUESTED → LEAD_CAPTURED → CLOSED
```

Respuesta:

> Claro. Para que CAS pueda contactarte, compárteme tu nombre, empresa, teléfono, correo y una breve descripción de lo que necesitas resolver.

---

### Usuario pide precio

Respuesta base:

> El costo depende del tamaño del proyecto, condiciones actuales, cantidad de puntos, equipos requeridos y alcance de instalación. Para orientarte mejor, dime: ¿es para oficina, escuela, PyME o corporativo? ¿Y qué necesitas instalar o mejorar?

Después de 1 o 2 preguntas, pedir datos.

---

### Usuario no sabe qué necesita

Respuesta:

> Sin problema. Para ubicar mejor tu caso, dime qué te preocupa más en este momento: fallas de internet o red, comunicación telefónica, seguridad con cámaras/accesos, o infraestructura desordenada.

Opciones rápidas:

```text
Me falla la red o el WiFi
Necesito mejorar comunicación
Quiero mejorar seguridad
Tengo infraestructura desordenada
Estoy abriendo o renovando una oficina
```

---

## 7. Flujo por conversación extendida

Activación:

```text
messageCount >= 14
```

Acción:

- Resumir lo entendido.
- Indicar que ya hay suficiente contexto.
- Pedir datos.

Mensaje:

> Ya tengo suficiente contexto para orientar tu caso. Para no alargar la conversación, puedo generar un resumen y enviarlo al equipo de CAS para que un especialista lo revise contigo. ¿Me compartes tu nombre, empresa, teléfono y correo?

Límite final:

```text
messageCount >= 20
```

Estado:

```text
MESSAGE_LIMIT_REACHED → CONTACT_REQUIRED_TO_CONTINUE
```

---

## 8. Flujo por rate limit

Activadores:

```text
Más de 3 conversaciones nuevas por IP en 1 hora
Más de 60 mensajes por IP en 1 hora
Más de 1 conversación activa por sesión
```

Mensaje:

> Por seguridad y para mantener un buen servicio, alcanzaste el límite temporal de uso del asistente. Puedes dejar tus datos en el formulario de contacto y el equipo de CAS podrá revisar tu solicitud.

Regla: no llamar al LLM cuando el rate limit ya fue alcanzado.

---

## 9. Flujo por conversación expirada

Activador:

```text
30 minutos de inactividad
```

Mensaje:

> Esta conversación expiró por inactividad. Puedes iniciar un nuevo diagnóstico o dejar tus datos directamente en el formulario de contacto.

---

## 10. Flujo fuera de alcance

Primera respuesta:

> Por ahora CAS se enfoca en redes, telefonía IP, cableado estructurado, control de acceso y videovigilancia. Si tu necesidad está relacionada con alguno de estos temas, con gusto te ayudo a revisarla.

Si insiste:

> Esa solicitud está fuera del alcance de CAS. Para mantener la conversación enfocada, puedo ayudarte únicamente con temas relacionados con redes, telecomunicaciones y seguridad electrónica.

---

## 11. Flujo de rechazo a dejar datos

Respuesta:

> Claro, no hay problema. Con lo que me comentaste, la recomendación general sería revisar la infraestructura actual y validar el alcance técnico antes de definir una solución. Cuando quieras avanzar, puedes dejar tus datos para que CAS revise tu caso.

Regla: no insistir más de dos veces.

---

## 12. Flujo de datos incompletos

Ejemplo:

> Gracias, Juan. Para registrar correctamente la solicitud, también necesito tu empresa y correo electrónico.

Datos mínimos:

```text
Nombre
Empresa
Teléfono
Correo electrónico
```

---

## 13. Flujo de corrección de información

Ejemplo:

> Perfecto, actualizo el contexto: es para una oficina. Entonces la recomendación se mantiene enfocada en revisar la infraestructura de red y cobertura en ese espacio.

---

## 14. Recomendación por categoría

### NETWORK_IMPROVEMENT

> Tu caso parece relacionado con mejora de red. Lo recomendable sería revisar cobertura WiFi, estabilidad, cableado existente y cantidad de usuarios conectados.

### PHONE_COMMUNICATIONS

> Tu caso parece relacionado con telefonía IP y comunicaciones. Lo recomendable sería revisar cuántos usuarios o extensiones necesitan, si hay varias áreas u oficinas y cómo se comunican actualmente.

### SECURITY_ACCESS_CCTV

> Tu caso parece relacionado con control de acceso y videovigilancia. Lo recomendable sería revisar qué áreas necesitas proteger, cuántos accesos existen y si buscas cámaras, control de entrada o ambos.

### INFRASTRUCTURE_ORDER

> Tu caso parece relacionado con ordenamiento de infraestructura. Lo recomendable sería revisar rack, cableado, etiquetado, canalización y posibles puntos de falla.

### INTEGRAL_PROJECT

> Tu caso parece un proyecto integral porque combina varias necesidades de red, comunicación y seguridad. Lo recomendable sería revisar el alcance completo desde el inicio para diseñar una solución ordenada.

---

## 15. Respuesta esperada del backend por turno

```json
{
  "conversationId": "uuid",
  "message": "Por lo que me comentas, tu caso parece relacionado con redes y cableado estructurado...",
  "state": "SUMMARY_READY",
  "primaryCategory": "NETWORK_IMPROVEMENT",
  "secondaryCategory": "INFRASTRUCTURE_ORDER",
  "leadIntent": "MEDIUM",
  "messageCount": 8,
  "shouldRequestContact": true,
  "limitWarning": false,
  "summary": {
    "mainNeed": "Mejorar cobertura WiFi y estabilidad de red",
    "context": "Oficina de dos pisos con aproximadamente 35 usuarios",
    "suggestedService": "Redes y cableado estructurado",
    "recommendedNextStep": "Revisión técnica"
  }
}
```

---

## 16. Reglas frontend

1. Mostrar chat dentro del módulo “Qué necesitas resolver”.
2. Mostrar estados de carga.
3. Deshabilitar input cuando la conversación esté cerrada.
4. Mostrar CTA hacia formulario cuando haya límite o cierre.
5. Mostrar resumen cuando el backend lo entregue.
6. Permitir enviar datos de contacto dentro del chat.
7. Evitar múltiples conversaciones activas por sesión.

---

## 17. Reglas backend

1. Crear y recuperar conversaciones.
2. Guardar mensajes.
3. Contar mensajes por conversación.
4. Validar rate limit por IP.
5. Validar sesión anónima.
6. Expirar conversaciones inactivas.
7. Evitar llamar al LLM si se alcanzó un límite.
8. Ejecutar fallback de contacto cuando aplique.
9. Extraer o validar datos de lead.
10. Guardar lead.
11. Enviar notificación interna.
12. Responder con estado conversacional claro.

---

## 18. Decisión final del flujo MVP

La conversación ideal debe resolverse en aproximadamente:

```text
6 a 10 mensajes totales
```

Límite máximo:

```text
20 mensajes totales
```

A partir de:

```text
14 mensajes totales
```

el agente debe iniciar cierre hacia captura de datos.

La meta no es que el agente responda todo. La meta es que convierta una necesidad confusa en un lead claro y accionable para CAS.

---

## 19. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
