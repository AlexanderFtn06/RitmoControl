# AGENTS.md — RitmoControl

## Stack y estructura

- App Android personal, un solo módulo `:app`. Paquete base: `com.faustino.ritmocontrol`.
- Kotlin, Jetpack Compose (Material 3), Room, Coroutines/Flow, Hilt, Navigation Compose.
- MVVM con capas `ui`, `domain` y `data`, patrón Repository.
- Estructura por capas (no por funcionalidad):
  - `data/local`: entidades Room, DAOs, `RitmoControlDatabase` y `Converters`.
  - `data/repository`: implementaciones de los repositorios.
  - `domain`: modelos e interfaces de repositorio.
  - `di`: módulos de Hilt (`DatabaseModule`).
  - `ui/theme`: el tema de Compose.
  - `ui/<funcionalidad>`: pantallas, componentes y ViewModels
    (`activities`, `timer` —incluye historial— y `summary`).
- No crear carpetas vacías ni archivos `.gitkeep`: una carpeta existe cuando tiene contenido.
- Un archivo por componente (modelo, entidad, DAO, repositorio, ViewModel, pantalla).
- En `domain`, los modelos e interfaces van directamente en la carpeta `domain`
  (sin subcarpetas `model` ni `repository`).

## Capas

- `domain`: Kotlin puro. Prohibido importar `android.*`, `androidx.*` o Room.
  Solo modelos, interfaces de repositorio y reglas de negocio.
- `data/local`: entidades Room, DAOs, `RitmoControlDatabase`, `Converters` y mappers.
- `data/repository`: implementaciones de los repositorios (usan los DAOs).
- `ui`: pantallas, componentes y ViewModels, agrupados por funcionalidad
  en `ui/<funcionalidad>`. Un ViewModel por pantalla.
  Los Composables no acceden a datos: reciben estado y emiten eventos.
  El estado y la lógica de pantalla viven en el ViewModel.
- Dependencias: `ui -> domain <- data`. La inyección se hace con Hilt.
  Usar inyección por constructor; no usar service locator ni singletons manuales.

## Tiempo

- Persistir siempre en UTC como `Instant` (epoch millis en SQLite).
- Convertir a zona horaria local solo en la capa `ui`.
- `endTime == null` significa entrada activa.
- Debe existir como máximo una entrada activa. La garantía se implementa en la
  fase 2 dentro de una transacción del repositorio.
- La consulta por rango devuelve los registros que se solapan:
  `startTime < fin AND (endTime IS NULL OR endTime > inicio)`.

## Modelo

- IDs con `UUID`.
- `TrackedActivity.color` es un ARGB `Long`.
- El nombre de actividad no es único.
- Las actividades solo se archivan (`isArchived`), no se borran.
- FK `time_entries.activityId -> tracked_activities.id` con `onDelete = RESTRICT`.

## Room

- Usar KSP, nunca kapt.
- Esquemas exportados en `app/schemas` y versionados en Git.
- Cada cambio de esquema sube `version` y añade una `Migration`.
  No usar `fallbackToDestructiveMigration`.
- DAOs: `suspend` para escrituras y `Flow` para lecturas observables.

## Build y versiones

- Todas las versiones viven en `gradle/libs.versions.toml`.
- AGP 9 usa Kotlin integrado: no aplicar `org.jetbrains.kotlin.android`.
  El plugin `org.jetbrains.kotlin.plugin.compose` define la versión de Kotlin.
- minSdk 26 (permite `java.time` sin desugaring), targetSdk 37.
- Antes de dar una tarea por terminada: `.\gradlew.bat :app:assembleDebug`.

## UI

- Material 3. No añadir pantallas ni lógica de cronómetro sin que se pida.
- Sin lógica de negocio en Composables.
