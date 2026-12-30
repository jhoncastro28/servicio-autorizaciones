# Riesgos técnicos

| # | Riesgo | Probabilidad | Impacto |
|---|---|---|---|
| 1 | Autorizaciones PENDIENTE que nadie resuelve | Media | Alto |
| 2 | Pérdida de la clave de cifrado | Baja | Alto |
| 3 | Caída prolongada de la Agenda | Media | Medio |

## 1. Autorizaciones PENDIENTE que nadie resuelve

**Qué puede pasar:** si la Agenda no responde, la autorización queda PENDIENTE y retiene cupo. En un servicio con cupo 1, como la cirugía de cataratas, el afiliado no podría volver a pedirlo en esa anualidad.

**Probabilidad: media.** Las respuestas lentas suelen resolverse con la consulta por referencia. Quedan pendientes las solicitudes hechas mientras la Agenda está saturada o caída, o si el servicio se detiene durante la reserva.

**Impacto: alto.** Una persona se queda sin respuesta sobre su atención.

**Mitigación:**
- Ahora: soporte revisa a diario las PENDIENTE y consulta en la Agenda la referencia `AUT-{id}`.
- Siguiente paso: una tarea que haga esa consulta y confirme las que tengan reserva, más una alerta por antigüedad.

## 2. Pérdida de la clave de cifrado

**Qué puede pasar:** sin `CLAVE_DIAGNOSTICO` no se pueden leer los diagnósticos guardados. Las consultas que los incluyen fallarían.

**Probabilidad: baja.** La clave cambia poco, pero hoy depende de una variable de entorno.

**Impacto: alto.** Se perdería información de la historia clínica de forma permanente.

**Mitigación:**
- Antes de producción: guardar la clave en un gestor de secretos, con copia separada de la base de datos.
- Siguiente paso: guardar junto a cada dato la versión de la clave, para poder rotarla.

## 3. Caída prolongada de la Agenda

**Qué puede pasar:** cada solicitud aprobada puede esperar hasta unos 8 segundos: dos intentos y dos consultas. Si llegan muchas, ocupan los hilos del servidor y también se retrasan las consultas.

**Probabilidad: media.** Es un sistema de un tercero, y su contrato ya prevé la saturación.

**Impacto: medio.** El servicio se vuelve lento, pero no agota las conexiones a la base ni duplica reservas.

**Mitigación:**
- Ahora: tiempo de espera de 2 segundos y un solo reintento.
- Siguiente paso: un cortacircuitos que deje las solicitudes en PENDIENTE sin esperar mientras la Agenda siga caída, y una alerta por la cantidad de PENDIENTE.
