# Plan — Rediseño de la pantalla Historial (paso 4, teal)

Revisé `HistoryScreen`, `HistoryDaySection`, `HistoryEntryRow`, los dos diálogos, `HistoryUiState/Event` y el ViewModel. No hay tests de UI ni referencias externas a estos composables. El ViewModel y los estados se quedan intactos; solo cambia presentación.

## 1. Estructura de composables propuesta

```
HistoryScreen (Scaffold + TopAppBar "Historial" + ExtendedFAB teal)
├── isLoading → HistoryLoading        (spinner + "Cargando…", centrado)
├── isEmpty   → HistoryEmpty          (círculo primaryContainer + DateRange + mensaje)
└── LazyColumn(
      contentPadding = PaddingValues(
          start/end = Spacing.base,   // 16 dp
          top = Spacing.base,         // 16 dp
          bottom = 88.dp              // FAB 56 + 16 + 16
      ),
      verticalArrangement = Arrangement.spacedBy(Spacing.sm)  // 12 dp entre tarjetas
    )
    └── por cada día:
        ├── item(key = "day-{date}")  → HistoryDayHeader(day)      (con animateItem)
        └── items(day.entries, key = id) → HistoryEntryCard(entry) (con animateItem)
```

- Se **aplana** la lista: cada día aporta un ítem de cabecera y N ítems de registro. Así las tarjetas tienen `key` propia, `animateItem()` funciona al añadir/quitar y el espaciado de 12 dp lo controla la `LazyColumn`.
- `HistoryDaySection` desaparece como agrupador; su cabecera pasa a `HistoryDayHeader`.
- El FAB sigue condicionado a `uiState.canAdd` y los diálogos se quedan fuera del `Scaffold`, como ahora.

## 2. Cómo se ve cada estado

- **Carga**: columna centrada con `CircularProgressIndicator` + “Cargando…”, con 16 dp laterales, igual que Cronómetro y Resumen.
- **Vacío**: círculo `primaryContainer` con `Icons.Filled.DateRange` (core), mensaje `history_empty` centrado y 16 dp laterales. El FAB “Nuevo registro” sigue visible si `canAdd`.
- **Contenido**:
  - **Cabecera de día**: fila con la fecha abreviada (`formatDayHeader`, ya existente) en `titleMedium` y, a la derecha, el total del día en una **píldora `primaryContainer`/`onPrimaryContainer`** con `labelLarge`. 8 dp extra arriba para dar aire entre grupos.
  - **Tarjeta de registro**: `Card` `surfaceContainerHigh` con **franja vertical de 6 dp** del color de la actividad, nombre en `titleMedium` (1 línea + ellipsis), tramo horario `HH:mm – HH:mm` en `bodyMedium`, duración en `titleMedium` tabular y dos `IconButton` de 48 dp (editar y borrar; borrar teñido de `error`).
  - Márgenes laterales de 16 dp, 12 dp entre tarjetas y 88 dp al final para que el FAB no tape el último registro.
- **Diálogos**:
  - **Alta/edición**: `AlertDialog` con forma `extraLarge` y `surfaceContainerHigh`; campos outlined con forma `medium`; error visible en una superficie `errorContainer`/`onErrorContainer`; Guardar como `Button` primario y Cancelar como `TextButton`; Guardar deshabilitado mientras `isSaving`.
  - **Borrado**: `AlertDialog` con icono de papelera en `error`, confirmación destructiva en `colorScheme.error` y cancelación neutra.

## 3. Archivos a crear o modificar

### Renombrar / crear
- **`HistoryEntryRow.kt` → `HistoryEntryCard.kt`**: `HistoryEntryCard(entry, onEvent, modifier)` con el diseño de tarjeta descrito y previews claro/oscuro.
- **`HistoryDaySection.kt` → `HistoryDayHeader.kt`**: `HistoryDayHeader(day, modifier)` con fecha + píldora de total y previews claro/oscuro.

### Modificar
- **`HistoryScreen.kt`**:
  - Estados de carga y vacío cuidados.
  - `LazyColumn` aplanada con `key`, `animateItem()` condicionado a reducir animaciones y el espaciado definitivo.
  - FAB con `containerColor = primary` y `contentColor = onPrimary`.
  - Previews de carga, vacío y contenido en claro/oscuro.
- **`DeleteEntryDialog.kt`**: forma, colores del tema, icono de error y confirmación destructiva.
- **`TimeEntryEditorDialog.kt`**: forma del diálogo, `OutlinedTextField` con forma `medium`, botones de fecha/hora redondeados, error en superficie `errorContainer`, Guardar primario. Extraer el formulario a un composable privado `TimeEntryEditorForm` para poder previsualizarlo (sin tocar eventos ni estado).
- **`res/values/strings.xml`**: añadir solo `history_loading` = “Cargando…”. El resto ya existe (`history_add`, `history_edit`, `history_delete`, `history_day_total`, `history_empty`, textos del editor y del borrado).

### Sin cambios
- `HistoryUiState.kt`, `HistoryEvent.kt`, `HistoryViewModel.kt`, `domain`, `data` y pruebas.
- `ui/common/DateFormatter.kt` y `formatDayHeader` (la fecha ya es abreviada: “Vie 2 ene 2026”).
- Sin íconos nuevos: `Add`, `Edit`, `Delete` y `DateRange` están en `material-icons-core`.

## 4. Transiciones y reducir animaciones

- `Modifier.animateItem()` en cabeceras y tarjetas para que aparezcan/desaparezcan y se reordenen con suavidad al guardar o borrar.
- Con `rememberReducedMotionEnabled()` (ya existe), se usa `Modifier` sin `animateItem()`.
- Los diálogos conservan su animación propia de Material 3, que respeta la escala de animación del sistema.
- No se anima nada ligado a datos que cambien solos; el Historial no tiene ticker.

## 5. Verificación claro/oscuro con previews

- `HistoryScreen`: **6 previews** → carga, vacío y contenido con varios días, cada uno en claro y oscuro.
- `HistoryDayHeader`: claro/oscuro.
- `HistoryEntryCard`: claro/oscuro (incluyendo un nombre largo para comprobar elipsis y un registro que termina a las 00:00).
- `TimeEntryEditorForm`: claro/oscuro, con estado normal y con error visible.
- `DeleteEntryDialog`: claro/oscuro.
- Todas con `Surface(MaterialTheme.colorScheme.background)` donde aplique.

## 6. Bloques propuestos (uno por commit)

**Bloque 1 — Tarjeta de registro**
- Renombrar `HistoryEntryRow.kt` → `HistoryEntryCard.kt` y rediseñarla.
- Actualizar la llamada en `HistoryDaySection.kt` para que compile.
- Previews claro/oscuro.
- Build + tests.

**Bloque 2 — Cabecera de día y lista aplanada**
- Renombrar `HistoryDaySection.kt` → `HistoryDayHeader.kt` con fecha + píldora de total.
- Aplanar la `LazyColumn` de `HistoryScreen` usando `HistoryDayHeader` + `HistoryEntryCard`.
- Previews de la cabecera.
- Build + tests.

**Bloque 3 — Diálogo de borrado**
- Restyling de `DeleteEntryDialog.kt` (forma, icono y acción destructiva).
- Previews claro/oscuro.
- Build + tests.

**Bloque 4 — Diálogo de alta/edición**
- Restyling de `TimeEntryEditorDialog.kt` y extracción de `TimeEntryEditorForm`.
- Previews del formulario (normal y con error) en claro/oscuro.
- Build + tests.

**Bloque 5 — Pantalla, estados y espaciado**
- `HistoryScreen.kt`: carga, vacío, márgenes de 16 dp, 12 dp entre tarjetas, 88 dp al final, FAB teal, `animateItem()` con reduce-motion y previews de estado.
- `strings.xml`: `history_loading`.
- Build + tests.

Verificación en cada bloque: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` (143 pruebas, 0 fallos). Sin commits de mi parte.

## 7. Dudas antes de escribir código

1. **Cabecera del día**: ¿total en píldora teal (`primaryContainer`) como propongo, o texto plano a la derecha? Recomiendo la píldora.
2. **Marca de color en la tarjeta**: ¿franja vertical de 6 dp (más distintiva) o punto de 16 dp como en Resumen? Recomiendo la franja.
3. **Acciones editar/borrar**: ¿`IconButton` simples de 48 dp (borrar en `error`), o botones tonales con fondo? Recomiendo los simples para no cargar la tarjeta.
4. **Fecha/hora del editor**: ¿mantener los `OutlinedButton` actuales con forma redondeada, o convertirlos en `OutlinedTextField` de solo lectura? Recomiendo mantener los botones (mismo comportamiento, menos riesgo).
5. **Botón Guardar**: ¿`Button` primario relleno (más claro) o `TextButton` como ahora? Recomiendo el `Button` relleno.
6. **Cabeceras fijas (sticky)**: ¿las quieres pegadas arriba al hacer scroll? Recomiendo no añadirlas en esta pasada para mantenerlo simple y sin APIs experimentales.

Dime que apruebas el plan (y tus respuestas a las dudas) y empiezo por el Bloque 1.
