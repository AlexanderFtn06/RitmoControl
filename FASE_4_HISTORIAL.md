# Fase 4 — Historial, edición, registro manual y total de hoy

## Limpieza previa

He eliminado `PLAN_FASE_3.md` del repositorio y lo he dejado en un commit independiente:

- `f5a0c chore: eliminar plan de la fase 3`

Estamos en la rama `feat/fase-4-historial` y el árbol está limpio. No he creado ningún `PLAN_*.md`; este plan va solo en la respuesta.

---

## 1. Archivos a crear

### Dominio puro

| Archivo | Contenido |
|---|---|
| `domain/TimeRange.kt` | Rango `[inicio, fin)` con duración |
| `domain/HistoryDay.kt` | `DaySegment` y `HistoryDay` |
| `domain/HistoryCalculator.kt` | Rangos de día local, recorte por día, agrupación y totales por día |
| `domain/DailyTotals.kt` | Totales por actividad para una fecha, incluyendo la sesión activa |
| `domain/TimeEntryValidator.kt` | Validación pura: `fin > inicio` |

### UI de historial

| Archivo | Contenido |
|---|---|
| `ui/history/HistoryUiState.kt` | Estado único, días, registros y estado del editor |
| `ui/history/HistoryEvent.kt` | Eventos de pantalla |
| `ui/history/HistoryViewModel.kt` | Agrupación, edición, eliminación y registro manual |
| `ui/history/HistoryScreen.kt` | Pantalla con días, totales y FAB de nuevo registro |
| `ui/history/HistoryDaySection.kt` | Cabecera del día y sus registros |
| `ui/history/HistoryEntryRow.kt` | Fila de registro con editar/eliminar |
| `ui/history/TimeEntryEditorDialog.kt` | Alta manual y edición, con fecha/hora |
| `ui/history/DeleteEntryDialog.kt` | Confirmación de borrado |
| `ui/common/DurationFormatter.kt` | Formato compartido de duraciones |

### Tests nuevos

| Archivo | Contenido |
|---|---|
| `domain/HistoryCalculatorTest.kt` | Agrupación, medianoche, zonas y totales por día |
| `domain/DailyTotalsTest.kt` | Totales por actividad, sesión activa y recorte |
| `domain/TimeEntryValidatorTest.kt` | Validaciones de inicio/fin |
| `ui/history/HistoryViewModelTest.kt` | Listado, edición, borrado y alta manual |

## 2. Archivos a modificar

| Archivo | Cambio |
|---|---|
| `domain/TimeEntryRepository.kt` | `observeCompleted`, `create`, `update`, `delete` |
| `data/local/TimeEntryDao.kt` | `observeCompleted`, `@Update`, `deleteById` |
| `data/repository/TimeEntryRepositoryImpl.kt` | Implementación y validación |
| `di/ClockModule.kt` | Proveer `ZoneId.systemDefault()` |
| `ui/timer/TimerUiState.kt` | `todaySeconds` por actividad |
| `ui/timer/TimerViewModel.kt` | `ZoneId`, cálculo de hoy y ticker continuo |
| `ui/timer/TimerActivityRow.kt` | Mostrar “Hoy” y usar el formateador común |
| `ui/timer/TimerScreen.kt` | Preview y estado actualizado |
| `ui/RitmoControlNavHost.kt` | Tres destinos |
| `res/values/strings.xml` | Textos de historial, editor y totales |
| `app/src/test/.../ui/timer/TimerViewModelTest.kt` | Nuevos totales y `ZoneId` |
| `app/src/test/.../ui/timer/FakeTimeEntryRepository.kt` | Métodos nuevos del repositorio |
| `app/src/test/.../data/repository/TimeEntryRepositoryImplTest.kt` | Alta, edición y borrado |
| `AGENTS.md` | Añadir `history` a las funcionalidades de `ui` |

No hay cambios de esquema ni migración: solo nuevas consultas y `@Update`/`DELETE`.

---

## 3. Estado de la UI

### Historial

Un único `StateFlow<HistoryUiState>`:

- `days: List<HistoryDayUi>`
- `activities: List<TrackedActivity>`
- `isLoading: Boolean`
- `editor: TimeEntryEditorState?`
- `pendingDelete: HistoryEntryUi?`
- `canAdd: Boolean`

`HistoryDayUi`: fecha local, total del día en segundos y registros.
`HistoryEntryUi`: id, actividad, color, inicio/fin **recortados al día** y duración de ese tramo.

`TimeEntryEditorState` guarda fecha y hora locales de inicio y fin, actividad seleccionada, lista de actividades disponibles y errores de validación. El ViewModel convierte local → `Instant` con la `ZoneId` inyectada; los Composables solo emiten eventos.

### Cronómetro

`TimerActivityItem` añade `todaySeconds`. La pantalla sigue usando un único `TimerUiState`; no se crea un estado paralelo para los totales.

---

## 4. Cálculo por día y totales

Todo el cálculo vive en `domain` y recibe `ZoneId` y, cuando hace falta, el instante actual.

### Rangos de día

- `dayRange(date, zone)`: desde `date.atStartOfDay(zone)` hasta `date.plusDays(1).atStartOfDay(zone)`.
- El fin es exclusivo.
- Al usar `atStartOfDay(zone)`, los días con cambio de horario se calculan con su duración real.

### Recorte de un registro

Para cada registro y cada día:

- Se calcula el solapamiento con `max(inicio, inicioDía)` y `min(fin, finDía)`.
- Si el resultado no tiene duración positiva, no se incluye.
- Un registro que cruza medianoche genera dos tramos: uno para cada día.
- En el historial se muestran las horas **recortadas** de cada tramo; los totales suman exactamente esos tramos.

### Agrupación

- Solo se agrupan registros cerrados; la sesión activa no aparece en historial.
- Se recorren las fechas locales desde el inicio hasta el fin menos un nanosegundo, para no contar un fin exactamente a medianoche en el día siguiente.
- Días de más reciente a más antiguo; dentro de cada día, registros de más reciente a más antiguo.
- `HistoryDay.total` es la suma de las duraciones de sus tramos.

### Total de hoy por actividad

- `DailyTotals.totalsForDate(entries, date, zone, now)`.
- Para registros cerrados usa `endTime`; para la sesión activa usa `now`.
- Recorta cada registro al rango del día y agrupa por `activityId`.
- Una sesión empezada ayer solo cuenta desde medianoche en el total de hoy.
- El cronómetro recalcula el total en cada tick; la sesión en curso avanza cada segundo.

### Zona horaria y reloj

- `Clock` sigue siendo UTC para persistir y para las operaciones del cronómetro.
- `ZoneId.systemDefault()` se provee con Hilt y se inyecta en los ViewModels.
- Las funciones de dominio reciben la zona como parámetro, así que son puras y testeables.
- Si el usuario cambia la zona del dispositivo con la app abierta, el cambio se aplica al reiniciar. Lo dejo indicado como decisión.

---

## 5. Edición, eliminación y registro manual

### Editar

- Pulsar un registro abre el editor.
- El ViewModel carga el registro completo por `id` (no el tramo recortado), para que editar un registro que cruza medianoche no pierda las horas originales.
- Se puede cambiar actividad, fecha/hora de inicio y fecha/hora de fin.
- Al guardar se valida `fin > inicio` y que haya actividad.
- Se permite que inicio y fin estén en días distintos.
- Las horas se convierten de local a `Instant` con la zona inyectada.

### Eliminar

- Evento `DeleteClicked` → estado `pendingDelete`.
- Diálogo de confirmación con actividad y tramo horario.
- Solo al confirmar se llama al repositorio.
- Si el registro cruza medianoche y se borra desde uno de sus dos días, se borra el registro completo; el diálogo lo indica.

### Registro manual

- FAB “Nuevo registro” en Historial.
- Mismo diálogo, sin `entryId`.
- Valores iniciales: fin = ahora, inicio = ahora − 1 hora.
- Solo se pueden elegir actividades no archivadas.
- Se guarda como registro cerrado; no afecta a la entrada activa única.

### Actividades archivadas

- El historial muestra registros de actividades archivadas.
- Al editar, se mantiene la actividad actual aunque esté archivada y se ofrecen las no archivadas.
- En el alta manual solo se ofrecen actividades no archivadas.

### Selectores

- Material 3 `DatePickerDialog` y `TimePickerDialog` (verificados en la versión 1.4.0 actual).
- Selector de actividad con `ExposedDropdownMenuBox`.
- El estado de qué picker está abierto es estado local de Compose; no es lógica de negocio.

---

## 6. Navegación

Tres destinos en la barra inferior:

| Destino | Ruta | Icono |
|---|---|---|
| Cronómetro (inicio) | `timer` | `PlayArrow` |
| Historial | `history` | `DateRange` |
| Actividades | `activities` | `AutoMirrored.List` |

`DateRange` está en `material-icons-core`, así que no hace falta `material-icons-extended`. Se mantiene el guardado/restauración de estado de la barra actual.

---

## 7. Dependencias nuevas

**Ninguna.**

- `java.time` ya está disponible con `minSdk 26`.
- `DatePickerDialog` y `TimePickerDialog` ya vienen con Material 3 1.4.0.
- `DateRange`, `Add`, `Edit` y `Delete` ya están en `material-icons-core` 1.7.8.
- Robolectric y el resto de dependencias de test ya están configurados.
- Room no cambia de versión ni de esquema.

---

## 8. Pruebas

### Dominio

- Registro que cruza medianoche: dos días, duración repartida y totales correctos.
- Registro de varios días.
- Fin exactamente a medianoche.
- Mismo instante agrupado en `Europe/Madrid` y `America/New_York` produce días distintos.
- Cambio de horario de verano: duración real del día.
- Totales por actividad con sesión activa y con sesión empezada ayer.
- Validación: fin después, igual y antes del inicio.

### ViewModels

- Historial agrupa, ordena y calcula totales.
- Historial excluye la sesión activa.
- Editar cambia actividad, inicio y fin.
- Editar un registro que cruza medianoche conserva el registro completo.
- Guardar con fin ≤ inicio muestra error y no escribe.
- Eliminar exige confirmación; cancelar no borra.
- Alta manual crea un registro cerrado.
- Cronómetro muestra el total de hoy por actividad.
- El total de la actividad activa se actualiza cada segundo.
- La sesión activa empezada ayer solo suma la parte de hoy.
- Se mantienen los tests actuales de inicio, parada y cambio de actividad.

### Repositorio

- `observeCompleted` excluye la entrada activa.
- Crear registro manual cerrado.
- Actualizar actividad y horas.
- Borrar por id.
- Rechazar fin ≤ inicio.

---

## 9. Bloques propuestos, cada uno con commit

Seguiré el mismo ritmo que en la fase 3: al terminar cada bloque ejecuto `assembleDebug` y `testDebugUnitTest`, te digo el resultado, hago el commit del bloque y espero tu **“continúa”**.

| Bloque | Trabajo | Commit propuesto |
|---|---|---|
| 0 | Eliminar `PLAN_FASE_3.md` | `chore: eliminar plan de la fase 3` *(ya hecho: `f5a0c`)* |
| 1 | Dominio: rangos, agrupación por día, totales y validación + tests | `feat: cálculo de días, totales y validación de registros` |
| 2 | DAO, repositorio, `ZoneId` en Hilt y tests de datos | `feat: repositorio de registros para historial y edición` |
| 3 | Historial de solo lectura, navegación de tres destinos, strings y tests de agrupación | `feat: historial agrupado por día y navegación` |
| 4 | Editor, edición, eliminación con confirmación, alta manual y tests | `feat: edición, eliminación y registro manual` |
| 5 | Total de hoy en el cronómetro y tests | `feat: total diario por actividad en el cronómetro` |

El bloque 3 incluye actualizar `AGENTS.md` para reflejar `ui/history`.

---

## 10. Dudas

1. **Historial solo con registros cerrados**: la sesión activa no aparece hasta detenerla. ¿Correcto?
2. **Orden dentro de cada día**: propongo el más reciente primero, igual que los días. ¿Correcto?
3. **Registro que cruza medianoche**: propongo mostrar en cada día su tramo recortado (por ejemplo, 23:30–00:00 y 00:00–00:30) y que editar/eliminar desde cualquiera de los dos afecte al registro completo. ¿Correcto?
4. **Valores iniciales del registro manual**: fin = ahora, inicio = ahora − 1 hora. ¿Correcto?
5. **Solapamientos**: solo se valida que el fin sea posterior al inicio; se permiten registros solapados. ¿Correcto?
6. **Actividades archivadas**: se muestran y se pueden editar sus registros; el alta manual solo ofrece no archivadas. ¿Correcto?
7. **Cambio de zona horaria en caliente**: la zona se captura al iniciar la app; un cambio de zona del dispositivo requiere reiniciar. ¿Aceptable?
8. **Commits**: hago yo un commit por bloque después de verificar build y tests. ¿Confirmas?

No escribiré código hasta que apruebes el plan y resuelvas estas dudas.
