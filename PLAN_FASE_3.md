# Plan — Fase 3: cronómetro

> Estado: **pendiente de aprobación**. No se ha escrito código de la fase 3 todavía.

He revisado el estado actual: la estructura por capas y la pantalla de Actividades ya están implementadas (fases anteriores), y los tests existentes pasan (`:app:testDebugUnitTest` en verde). La fase 3 se apoya en eso; no hay que reestructurar el proyecto.

## 1. Archivos a crear

### Producción

| Archivo | Contenido |
|---|---|
| `data/repository/TimeEntryRepositoryImpl.kt` | Implementación con transacción de Room y mappers |
| `data/local/TimeEntryMappers.kt` | `TimeEntryEntity ↔ TimeEntry` |
| `di/ClockModule.kt` | `Clock.systemUTC()` como singleton de Hilt |
| `ui/timer/TimerScreen.kt` | Pantalla + `TimerRoute` (collecta el estado) |
| `ui/timer/TimerActivityRow.kt` | Fila de actividad: color, nombre, tiempo y botón |
| `ui/timer/TimerViewModel.kt` | Estado, ticker y acciones |
| `ui/timer/TimerUiState.kt` | `TimerUiState` + `TimerActivityItem` |
| `ui/timer/TimerEvent.kt` | Eventos `StartClicked` / `StopClicked` |

### Tests

| Archivo | Contenido |
|---|---|
| `ui/timer/FakeTimeEntryRepository.kt` | Fake con estado activo en memoria |
| `ui/timer/FakeClock.kt` | Reloj mutable para avanzar el tiempo |
| `ui/timer/TimerViewModelTest.kt` | Estado, inicio, parada, cambio y reapertura |
| `data/repository/TimeEntryRepositoryImplTest.kt` | Transacción real con Room en memoria (Robolectric) |

## 2. Archivos a modificar

| Archivo | Cambio |
|---|---|
| `gradle/libs.versions.toml` | `material-icons-core`, Robolectric y `androidx.test:core` |
| `app/build.gradle.kts` | Dependencias nuevas + `testOptions.unitTests.isIncludeAndroidResources` |
| `data/local/TimeEntryDao.kt` | Añadir `finishActive(endTime)`: cierra todas las activas |
| `di/RepositoryModule.kt` | Binding `TimeEntryRepositoryImpl → TimeEntryRepository` |
| `ui/RitmoControlNavHost.kt` | Barra inferior, dos rutas y Cronómetro como inicio |
| `res/values/strings.xml` | Textos de navegación y cronómetro |
| `data/repository/TrackedActivityRepositoryImpl.kt` | Imports tras mover el mapper |
| `data/repository/TrackedActivityMappers.kt` | **Mover** a `data/local/` (regla de AGENTS) |

No se toca `MainActivity`, `RitmoControlApp`, el tema, la pantalla de Actividades ni el esquema de Room (sigue en versión 1; los DAO queries no cambian tablas).

## 3. Estado de la UI y tiempo transcurrido

Un único `StateFlow<TimerUiState>`:

- `TimerUiState`: `activities: List<TimerActivityItem>`, `isLoading: Boolean`.
- `TimerActivityItem`: `id`, `name`, `color`, `isActive`, `elapsedSeconds`.
- El ViewModel combina:
  - actividades no archivadas (`TrackedActivityRepository.observeActive()`),
  - una “sesión” derivada de `TimeEntryRepository.observeActive()`.
- La sesión usa `flatMapLatest`:
  - sin entrada activa: emite `(null, clock.instant())` una sola vez;
  - con entrada activa: emite `(entrada, clock.instant())` inmediatamente y cada segundo.
- `elapsedSeconds` se calcula siempre como `Duration.between(startTime, clock.instant())`, acotado a cero. **No hay contador acumulado.**
- `stateIn(viewModelScope, WhileSubscribed(5_000), TimerUiState())`: al salir de la pantalla se deja de tickear; al volver se recalcula desde el `startTime` persistido.
- Si se cierra la app y se reabre, Room devuelve la entrada activa y el tiempo se recalcula desde `startTime`; el cronómetro sigue correcto.
- Los Composables solo reciben `TimerUiState` y emiten `TimerEvent`; no acceden a repositorios.
- La fila activa muestra el tiempo (`MM:SS` o `HH:MM:SS`) y **Detener**; las demás muestran **Iniciar**.

## 4. Entrada activa única

`TimeEntryRepositoryImpl` recibe `RitmoControlDatabase` y `TimeEntryDao`:

- `start(activityId, at)` dentro de `database.withTransaction`:
  1. Lee la entrada activa.
  2. Si ya es de la misma actividad, no hace nada (no reinicia). *(decisión a confirmar)*
  3. Si es otra, ejecuta `finishActive(at)` y usa el mismo instante como `startTime` de la nueva.
  4. Inserta la nueva entrada con `endTime = null`.
- `stop(at)` dentro de `database.withTransaction`: lee la activa, ejecuta `finishActive(at)` y devuelve la entrada cerrada (o `null`).
- `finishActive` actualiza **todas** las filas con `endTime IS NULL`, no solo una: así, incluso con datos heredados inconsistentes, nunca quedan dos activas.
- Room serializa las transacciones de escritura, por lo que el read-modify-write es atómico.

`observeOverlapping` se implementa igualmente (mapea el DAO existente), aunque el cronómetro no lo use todavía.

## 5. Reloj inyectado

- Hilt provee `java.time.Clock` (`Clock.systemUTC()`) en `di/ClockModule.kt`.
- `TimerViewModel` recibe el `Clock` e inyecta `clock.instant()` en `start`, `stop` y en cada emisión del ticker.
- El repositorio sigue recibiendo `at: Instant` explícito: la lógica de datos es determinista y los tests no necesitan tocar el reloj del sistema.
- En tests se usa `FakeClock`, que permite avanzar el tiempo y comprobar que el transcurrido se recalcula.

## 6. Navegación

- `RitmoControlNavHost` pasa a ser el shell de la app:
  - `Scaffold` con `NavigationBar` inferior.
  - Destinos `timer` (inicio) y `activities`.
  - `launchSingleTop`, `saveState`/`restoreState` y `popUpTo` al destino inicial.
- Iconos: `PlayArrow` para Cronómetro y `List` para Actividades (de `material-icons-core`).
- La pantalla de Actividades se mantiene tal cual; el padding del `Scaffold` raíz se aplica al `NavHost` y se consumen los insets para no duplicar espacio con su `Scaffold` interno.

## 7. Pruebas

### ViewModel (fakes + reloj falso)

- Estado inicial de carga.
- Solo se muestran actividades no archivadas.
- Iniciar activa la actividad y usa el instante del reloj.
- El tiempo transcurrido avanza al avanzar reloj y tiempo virtual.
- Detener finaliza la activa.
- Iniciar otra actividad detiene la anterior y deja solo la nueva activa.
- Recrear el ViewModel con el mismo repositorio mantiene la activa y el tiempo (simula cerrar y reabrir la app).

### Repositorio (Room en memoria, Robolectric)

- `start` sin activa crea una entrada activa.
- `start` con otra activa cierra la anterior y deja exactamente una activa.
- `start` de la misma actividad no reinicia (si se aprueba).
- `stop` cierra la activa y devuelve la entrada.
- Solapamiento: una entrada abierta se devuelve en cualquier rango que la cruce.

## 8. Dependencias nuevas

| Dependencia | Versión | Uso |
|---|---|---|
| `androidx.compose.material:material-icons-core` | BOM actual | Iconos de la barra inferior |
| `org.robolectric:robolectric` | 4.18.1 (test) | Room real en tests JVM |
| `androidx.test:core` | 1.7.0 (test) | `ApplicationProvider` para Room |

No cambian AGP, Kotlin, Room, Hilt, Navigation ni Compose. El `Clock` es del JDK.

## 9. Dudas

1. **Iniciar la misma actividad ya activa**: ¿no-op (recomendado, no reinicia el tiempo) o reiniciar la entrada?
2. **Tests del repositorio real**: ¿añado Robolectric + Room en memoria (recomendado, prueba la transacción de verdad) o prefieres solo tests de ViewModel con fakes, sin dependencias nuevas?
3. **Actividad activa archivada**: hoy se puede archivar una actividad mientras corre; al desaparecer de la lista no habría botón Detener. ¿Lo dejamos fuera de fase 3, incluimos la activa aunque esté archivada, o impedimos archivar la que está activa?
4. **Errores del repositorio**: la pantalla de Actividades no muestra errores; ¿mantengo la misma línea (sin Snackbar) o añado feedback en el cronómetro?

## Verificación al terminar

- `.\gradlew.bat :app:assembleDebug`
- `.\gradlew.bat :app:testDebugUnitTest`
- Informe de archivos/versiones y sin commit.

---

No escribiré código hasta que apruebes el plan y resuelvas las dudas.
