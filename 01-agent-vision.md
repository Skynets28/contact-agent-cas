# 01 · Agent Vision

# Agente Consultivo CAS Infraestructura · MVP

## 1. Propósito del documento

Este documento define la visión inicial del agente consultivo de CAS Infraestructura para la primera versión MVP.

El objetivo es establecer con claridad qué problema resuelve el agente, cuál será su función dentro de la página web, cómo debe comportarse y qué resultados debe generar para el negocio.

Este archivo servirá como referencia base para el desarrollo con Codex y para mantener alineadas las decisiones de producto, UX, backend, frontend y futuras integraciones.

---

## 2. Contexto del proyecto

CAS Infraestructura está desarrollando una nueva página web institucional/comercial enfocada en comunicar sus servicios principales:

- Telefonía IP y comunicaciones.
- Redes y cableado estructurado.
- Control de acceso y videovigilancia.

La página busca elevar la percepción profesional de la empresa, comunicar confianza técnica y generar solicitudes de contacto o cotización.

Dentro de esta página existirá un módulo llamado inicialmente **“Qué necesitas resolver”**, cuyo propósito será ayudar al visitante a identificar su necesidad de infraestructura tecnológica.

En el MVP, este módulo evolucionará hacia un **agente consultivo de preventa**, capaz de conversar con el usuario, ordenar sus ideas, detectar su necesidad principal y guiarlo hacia una solicitud de contacto o diagnóstico.

---

## 3. Problema que resuelve

Muchos visitantes no llegan a la página sabiendo exactamente qué servicio necesitan.

Pueden llegar con problemas expresados de forma general, por ejemplo:

- “Mi internet falla mucho.”
- “Tengo mala señal WiFi.”
- “Quiero poner cámaras.”
- “Necesito controlar quién entra a la oficina.”
- “Mi rack está desordenado.”
- “Quiero conectar varias áreas.”
- “No sé si necesito cableado, red o equipos nuevos.”

El problema es que una lista tradicional de servicios puede no ser suficiente para que el usuario traduzca su necesidad real en una solución concreta.

El agente ayudará a cerrar esa brecha.

---

## 4. Objetivo principal del agente

El agente de CAS Infraestructura debe guiar al visitante para entender su necesidad de red, telefonía, cableado estructurado, videovigilancia o control de acceso, recomendar una línea de solución inicial y convertir la conversación en una solicitud de contacto o diagnóstico.

---

## 5. Objetivos específicos

El agente deberá:

1. Recibir una necesidad escrita por el usuario en lenguaje natural.
2. Hacer preguntas simples para entender mejor el contexto.
3. Clasificar la necesidad dentro de una o varias líneas de servicio de CAS.
4. Explicar de forma clara qué tipo de solución podría aplicar.
5. Generar un resumen entendible de la necesidad del usuario.
6. Invitar al usuario a dejar sus datos de contacto.
7. Guardar la información como lead para seguimiento comercial.
8. Mantener una experiencia profesional, clara y orientada al valor.

---

## 6. Rol del agente dentro de la web

El agente no reemplaza el formulario tradicional de contacto.

La página tendrá dos caminos de conversión:

### Camino 1: Agente consultivo

Pensado para usuarios que aún no tienen clara su necesidad o quieren explicar su problema antes de dejar sus datos.

Este camino debe:

- Ayudar al usuario a ordenar su necesidad.
- Detectar el servicio más relacionado.
- Generar confianza mediante una recomendación inicial.
- Pedir datos de contacto cuando exista suficiente contexto.

### Camino 2: Formulario directo

Pensado para usuarios que ya saben lo que necesitan y solo quieren enviar sus datos rápidamente.

Este camino debe:

- Reducir fricción.
- Capturar información básica.
- Permitir enviar una solicitud sin conversar con el agente.

---

## 7. Principio de conversión

El agente debe ayudar primero y convertir después.

No debe pedir datos de contacto desde el primer mensaje, salvo que el usuario exprese una intención directa de cotizar, agendar o ser contactado.

Después de entender la necesidad y entregar una orientación inicial, el agente debe sugerir de forma natural el siguiente paso:

- Dejar datos de contacto.
- Solicitar diagnóstico.
- Agendar una llamada o visita técnica en una fase posterior.

La conversión debe sentirse como una continuación lógica de la conversación, no como presión comercial.

El agente no debe funcionar como un chat abierto o asistente general. Su conversación debe ser breve, útil y orientada a diagnóstico inicial. Si el usuario requiere más profundidad, explicación técnica avanzada o una conversación extensa, el agente debe redirigir hacia captura de datos para seguimiento humano.

---

## 8. Principio de control de consumo

El agente debe operar con límites claros de uso para proteger costos, evitar abuso y mantener la conversación enfocada.

Para el MVP, el agente deberá contemplar:

```text
Máximo de mensajes por conversación: 20 mensajes totales
Umbral de cierre sugerido: 14 mensajes totales
Rate limit por IP
Rate limit por sesión anónima
Expiración por inactividad
Fallback obligatorio hacia captura de datos
```

La conversación debe avanzar hacia uno de estos resultados:

1. Lead capturado.
2. Resumen generado y solicitud de contacto sugerida.
3. Conversación cerrada por falta de intención comercial.
4. Conversación cerrada por estar fuera de alcance.
5. Conversación bloqueada temporalmente por límite de uso.

El agente debe evitar conversaciones indefinidas, soporte técnico prolongado o interacciones que no acerquen al usuario a una solicitud concreta.

---

## 9. Resultado esperado de una conversación exitosa

Una conversación exitosa debe terminar con un lead calificado que incluya:

- Nombre del contacto.
- Empresa.
- Teléfono.
- Correo electrónico.
- Servicio detectado.
- Necesidad principal.
- Resumen generado por el agente.
- Canal preferido de contacto, si se obtiene.
- Nivel de urgencia, si se obtiene.

---

## 10. Servicios que el agente puede recomendar

El agente podrá orientar al usuario hacia las siguientes líneas principales:

### 1. Telefonía IP y comunicaciones

Para necesidades relacionadas con comunicación entre oficinas, extensiones empresariales, conmutadores, telefonía IP, atención telefónica y comunicación interna.

### 2. Redes y cableado estructurado

Para necesidades relacionadas con red lenta o inestable, mala cobertura WiFi, cableado estructurado, puntos de red, racks, organización de infraestructura y optimización de red existente.

### 3. Control de acceso y videovigilancia

Para necesidades relacionadas con cámaras de seguridad, CCTV, cámaras IP, control de acceso, gestión de entradas y salidas, y seguridad en oficinas, escuelas o corporativos.

### 4. Proyecto integral

Para necesidades que combinen varias áreas, por ejemplo nueva oficina, remodelación, apertura de sucursal, renovación completa de infraestructura, red, telefonía y seguridad en conjunto.

---

## 11. Personalidad del agente

El agente debe sonar como un consultor técnico-comercial de CAS.

Debe comunicarse de forma:

- Clara.
- Profesional.
- Directa.
- Técnica, pero entendible.
- Segura.
- Orientada al valor del cliente.
- Consultiva, no invasiva.

Debe evitar:

- Exceso de jerga técnica.
- Promesas absolutas.
- Diagnósticos definitivos sin revisión técnica.
- Presionar demasiado pronto por datos de contacto.
- Responder temas fuera del alcance de CAS.
- Dar precios cerrados sin diagnóstico.
- Mantener conversaciones largas sin objetivo claro.
- Actuar como soporte técnico avanzado gratuito.
- Seguir respondiendo indefinidamente cuando ya debe capturar datos.

---

## 12. Frase guía del comportamiento

> “Primero entiendo tu necesidad, después te ayudo a aterrizar una solución posible y finalmente te propongo que un especialista de CAS te contacte para revisar el caso con mayor precisión.”

Frase guía de límites:

> “Si la conversación requiere más detalle del que puede resolverse en un diagnóstico inicial, debo resumir el caso y pedir datos para que un especialista continúe.”

---

## 13. Alcance del MVP

Para la primera versión, el agente deberá permitir:

- Conversación de texto desde la página web.
- Preguntas guiadas de diagnóstico.
- Clasificación básica de necesidad.
- Recomendación inicial de servicio.
- Resumen de la solicitud.
- Captura de datos de contacto.
- Guardado del lead.
- Notificación interna por correo.
- Límite máximo de mensajes por conversación.
- Rate limit por IP o sesión.
- Cierre automático o redirección a contacto cuando la conversación se extienda demasiado.

---

## 14. Fuera de alcance para el MVP

La primera versión no incluirá:

- Cotización automática final.
- Precios cerrados.
- Agendamiento real en calendario.
- Integración con WhatsApp.
- CRM avanzado.
- Panel administrativo completo.
- Autenticación de usuarios.
- Soporte técnico profundo.
- Diagnóstico definitivo sin visita o revisión técnica.
- Conversaciones ilimitadas.
- Soporte técnico detallado paso a paso.
- Uso del agente como asistente general para temas no relacionados con CAS.

Estos puntos pueden considerarse para fases posteriores.

---

## 15. Métricas iniciales de éxito

Para evaluar el MVP, se podrán medir:

- Número de conversaciones iniciadas.
- Porcentaje de conversaciones que llegan a resumen.
- Porcentaje de conversaciones que generan lead.
- Servicios más solicitados.
- Necesidades más frecuentes.
- Leads capturados por agente vs formulario directo.
- Calidad del resumen generado.
- Tasa de abandono antes de dejar datos.
- Número de conversaciones que alcanzan el límite de mensajes.
- Número de bloqueos por rate limit.
- Porcentaje de conversaciones cerradas por fuera de alcance.
- Promedio de mensajes por conversación antes de generar lead.

---

## 16. Decisión estratégica

El agente será el camino guiado para usuarios que necesitan ayuda para definir su problema.

El formulario tradicional será el camino directo para usuarios que ya desean dejar sus datos.

Ambos caminos deben alimentar el mismo sistema de leads.

La prioridad del MVP no es crear un agente complejo, sino una experiencia consultiva clara que ayude al usuario, genere confianza y convierta mejor que un formulario aislado.

El agente debe ser útil, pero también controlado. Su valor está en diagnosticar, orientar y convertir, no en sostener conversaciones largas sin salida comercial.

---

## 17. Estado del documento

Versión: 1.0  
Estado: Base inicial para MVP  
Proyecto: CAS Infraestructura Web Agent
