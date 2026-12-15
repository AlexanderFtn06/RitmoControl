# Plan — Rediseño de la pantalla Resumen (paso 3, teal)

Leí la pantalla actual, sus componentes, el ViewModel y los tests. No hay tests de UI ni referencias a estos composables fuera de `ui/summary`, así que puedo reestructurarlos sin afectar pruebas. El ViewModel emite **cada segundo** cuando hay una sesión activa en la semana actual, y eso condiciona cómo animar sin que la pantalla tiemble.

## 1. Estructura de composables propuesta

```
SummaryScreen (Scaffold + TopAppBar "Resumen")
└── when isLoading → SummaryLoading            (spinner + "Cargando…", centrado)
    else → Column(fillMaxSize)
        ├── SummaryHeroCard                     (nuevo encabezado destacado)
        │     ├── Row: [‹]  "Esta semana"/rango  [›]
        │     ├── "Total de la semana"
        │     ├── total grande tabular
        │     └── TextButton "Volver a esta semana" (solo si no es la actual)
        ├── SummaryViewModeChips                (chips teal centrados)
        └── AnimatedContent/Crossfade(key = weekStart + viewMode, weight 1f)
              ├── isEmpty → SummaryEmpty        (círculo + BarChartIcon + mensaje)
              └── LazyColumn(16dp, spacedBy 12dp)
                    ├── BY_ACTIVITY → SummaryActivityRow  (× items, animateItem)
                    └── BY_CATEGORY → SummaryCategoryRow  (× items, animateItem)
```

- El **hero** sustituye al `SummaryWeekHeader` + `SummaryTotalCard` actuales: rango, navegación y total en una sola tarjeta `primaryContainer`.
- **No** muevo el reparto de datos: `activities`, `categoryRows`, `totalSeconds` y `viewMode` se consumen tal cual. Nada de lógica de negocio en Composables.
- La lista se queda en `uiState.activities` / `uiState.categoryRows`; solo presentación.

## 2. Cómo se ve cada estado

- **Carga** (solo ocurre en el arranque en frío; al cambiar de semana no se activa): columna centrada con `CircularProgressIndicator` y texto, igual que el Cronómetro.
- **Vacío**: hero + chips siguen visibles (permiten navegar a otra semana). Debajo, estado centrado: círculo `primaryContainer` con `BarChartIcon`, y `summary_empty` como cuerpo.
- **Por actividad**: filas con punto de color, nombre, “N registros” (+ “Archivada”), duración a la derecha, porcentaje y barra gruesa.
- **Por categoría**: mismas filas; “Sin categoría” con `MaterialTheme.colorScheme.outline` como color neutro (comportamiento actual, se conserva).
- **Sesión activa en la semana actual**: el total y las filas se actualizan cada segundo; sin animaciones disparadas por el ticker (ver §4).

## 3. Componentes y archivos

### Crear / renombrar

- **`ui/common/AppIcons.kt`** → añadir `BarChartIcon` con `ImageVector` + `addPathNodes` (mismo patrón que `PlayArrowIcon`/`StopIcon`). Ruta de barras tipo Material `bar_chart`:
  `M5,9.2 H8 V19 H5 Z  M10.6,5 H13.4 V19 H10.6 Z  M16.2,13 H19 V19 H16.2 Z`
  Sin dependencias nuevas.
- **`ui/summary/SummaryWeekHeader.kt` → `SummaryHeroCard.kt`** (rename): función `SummaryHeroCard`, absorbe el total. Mantiene `formatWeekRange` (que ya usa `summary_week_range`).
  - `Card(primaryContainer / onPrimaryContainer, shapes.large)`.
  - Flechas con `Icons.AutoMirrored.Filled.KeyboardArrowLeft/Right` (ya disponibles en `material-icons-core`, no extended), teñidas con `onPrimaryContainer`; derecha deshabilitada según `canGoNext`.
  - Total con `displaySmall` tabular (36sp), `maxLines = 1`.
  - “Esta semana” como título si `isCurrentWeek`; si no, el rango como título. El rango se mantiene debajo cuando es la semana actual.
  - “Volver a esta semana” como `TextButton` con contenido `onPrimaryContainer`.

### Modificar

- **`ui/RitmoControlNavHost.kt`**: cambiar `Icons.Filled.Info` por `BarChartIcon` en la pestaña Resumen. El `contentDescription` sigue en `null` porque el ítem ya tiene etiqueta.
- **`ui/summary/SummaryScreen.kt`**:
  - Usar `SummaryHeroCard` y eliminar el `SummaryTotalCard` privado.
  - Estados de carga y vacío cuidados.
  - `AnimatedContent`/`Crossfade` solo alrededor de la lista.
  - `LazyColumn` con `key` y `Modifier.animateItem()` condicionado a reducir animaciones.
  - Previews de todos los estados en claro y oscuro.
- **`ui/summary/SummaryViewModeChips.kt`**: chips centrados con estilo teal.
  - Seleccionado: contenedor `primary`, etiqueta `onPrimary`, sin borde.
  - No seleccionado: `surfaceContainerHigh` / `onSurfaceVariant`, borde `outlineVariant` opcional.
  - Se mantiene `FlowRow` centrado para soportar fuentes grandes. Previews claro/oscuro.
- **`ui/summary/SummaryRowContent.kt`**: fila compartida rediseñada.
  - `Card(surfaceContainerHigh, shapes.large)` con padding `Spacing.base`.
  - Punto de color, nombre `titleMedium`, registros `bodySmall` + “Archivada”.
  - Derecha: duración `titleMedium` (tabular) y porcentaje `labelMedium`.
  - Barra: **10 dp de alto**, extremos totalmente redondeados (`CircleShape`), pista `surfaceContainerHighest`, relleno con el color de la actividad/categoría.
  - Ancho animado con `animateFloatAsState`; con reducir animaciones, `snap()`.
  - Previews claro/oscuro para actividad, categoría y “Sin categoría”.
- **`res/values/strings.xml`**: añadir solo `summary_loading` = “Cargando…”. El resto de textos ya existe (`summary_empty`, `summary_total_label`, `summary_week_range`, `summary_current_week`, `summary_back_to_current_week`, `summary_percentage`, `summary_entry_count`, `category_none`, `activities_archived_label`).

### Sin cambios

- `SummaryActivityRow.kt` y `SummaryCategoryRow.kt` (solo llaman a `SummaryRowContent`).
- `SummaryUiState.kt`, `SummaryEvent.kt`, `SummaryViewMode.kt`, `SummaryViewModel.kt`, `domain`, `data` y todas las pruebas.

## 4. Transiciones y “reducir animaciones”

Punto clave: `uiState` cambia cada segundo con una sesión activa. Por eso:

- **No** animo sobre `uiState` completo. Las transiciones se disparan solo con la clave `(weekStart, viewMode)`.
- Lista: `AnimatedContent`/`Crossfade` con fade + deslizamiento vertical sutil (~8 dp, 180–220 ms).
- Barras: animación de ancho por cambio de porcentaje (no por `totalSeconds`), así no animan en cada tick.
- `animateItem()` para reordenaciones suaves de filas.
- Con `rememberReducedMotionEnabled()` (ya existe en `ui/common`):
  - Sin crossfade: se renderiza la lista directamente.
  - Sin animación de barra: `snap()`.
  - Sin `animateItem()`.
- El total del hero se actualiza sin animación (evita “latidos” cada segundo).

## 5. Verificación claro/oscuro con previews

- `SummaryScreen`: **8 previews** → cargando, vacío, por actividad y por categoría, cada uno en claro y oscuro (`uiMode = NIGHT_YES` + `darkTheme = true/false`).
- `SummaryHeroCard`: 4 previews → semana actual y semana pasada, claro/oscuro.
- `SummaryViewModeChips`: claro/oscuro.
- `SummaryRowContent`: actividad, categoría y “Sin categoría”, claro/oscuro.
- Todas envueltas en `Surface(MaterialTheme.colorScheme.background)` para que el fondo del preview sea correcto.

## 6. Bloques propuestos (uno por commit)

**Bloque 1 — Ícono de la barra inferior**
- `AppIcons.kt` (`BarChartIcon`) + `RitmoControlNavHost.kt`.
- Verificar build y tests.

**Bloque 2 — Hero de la semana**
- Renombrar `SummaryWeekHeader.kt` → `SummaryHeroCard.kt` con total, rango y navegación integrados.
- Cablear en `SummaryScreen.kt` y eliminar `SummaryTotalCard`.
- Previews claro/oscuro.
- Verificar build y tests.

**Bloque 3 — Chips teal**
- Restyling de `SummaryViewModeChips.kt` + previews.
- Verificar build y tests.

**Bloque 4 — Filas y barras**
- `SummaryRowContent.kt`: tarjeta, fila, barra de 10 dp redondeada y animada con reduce-motion.
- Previews (actividad, categoría, sin categoría; claro/oscuro).
- Verificar build y tests.

**Bloque 5 — Estados y transiciones**
- `SummaryScreen.kt`: carga, vacío, contenido, `Crossfade` por semana/modo, `animateItem()`, spacing/padding.
- `strings.xml`: `summary_loading`.
- 8 previews de estado.
- Verificar build y tests.

Verificación en cada bloque: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` (143 pruebas, 0 fallos). Sin commits de mi parte.

## 7. Dudas antes de escribir código

1. **Color del hero**: ¿`primaryContainer` (teal destacado, como la tarjeta activa del Cronómetro) o `surfaceContainerHigh` con el total en `primary`? Recomiendo `primaryContainer`.
2. **Tamaño del total**: ¿`displaySmall` (36sp, más seguro para totales largos como “123 h 45 min”) o `displayMedium` (45sp, más impactante)? Recomiendo `displaySmall`.
3. **Filas**: ¿tarjeta suave por fila (consistente con el Cronómetro) o filas planas con separador dentro de una sola superficie? Recomiendo tarjeta por fila.
4. **Carga**: ¿spinner a pantalla completa como el Cronómetro, o mantener hero + chips y mostrar el total como “—” mientras carga? Recomiendo el spinner (la carga solo ocurre al arrancar).
5. **Vacío**: ¿mantener hero + chips con el estado vacío debajo (permite navegar a otras semanas) o centrar el vacío ocupando toda la pantalla? Recomiendo mantener hero + chips.
6. **TopAppBar**: ¿mantener el título “Resumen” arriba, o quitarlo y dejar el hero como único encabezado? Recomiendo mantenerlo por consistencia con las demás pantallas.

Dime que apruebas el plan (y tus respuestas a las dudas) y empiezo por el Bloque 1.
