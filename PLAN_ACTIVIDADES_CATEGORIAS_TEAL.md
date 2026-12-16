# Plan — Rediseño de Actividades y Categorías (paso 5, teal)

> Estado: **pendiente de aprobación**. No se ha tocado código.
>
> Antes de empezar hay que resolver la **duda bloqueante** del nombre de la
> categoría en la tarjeta de actividad (sección 8).

## Restricciones de partida

- Seguir `AGENTS.md` y usar el tema, el `ColorPicker` y los componentes existentes.
- No modificar `domain`, `data`, ViewModels, estados, eventos ni pruebas existentes.
- No añadir dependencias (nada de `material-icons-extended`).
- No hacer commits; los hace el usuario.
- Trabajar en bloques pequeños, uno por commit, y parar al terminar cada uno.
- **Excepción posible**: la opción A de la duda bloqueante modificaría
  `ActivitiesUiState` y `ActivitiesViewModel`; requiere permiso explícito.

---

## 1. Estructura de composables

### Actividades

```
ActivitiesRoute
└── ActivitiesScreen
    ├── TopAppBar("Actividades") + TextButton("Categorías")
    ├── ExtendedFloatingActionButton("Nueva actividad" + Add, primary)
    ├── Column
    │   ├── ShowArchivedSwitch("Mostrar archivadas")
    │   └── when
    │       ├── ListLoadingState("Cargando…")
    │       ├── ListEmptyState(List, "No hay actividades…")
    │       └── LazyColumn
    │           └── ActivityCard
    └── ActivityEditorDialog
        └── ActivityEditorForm
```

### Categorías

```
CategoriesRoute
└── CategoriesScreen
    ├── TopAppBar("Categorías" + flecha atrás)
    ├── ExtendedFloatingActionButton("Nueva categoría" + Add, primary)
    ├── Column
    │   ├── ShowArchivedSwitch("Mostrar archivadas")
    │   └── when
    │       ├── ListLoadingState("Cargando…")
    │       ├── ListEmptyState(List, "No hay categorías…")
    │       └── LazyColumn
    │           └── CategoryCard
    └── CategoryEditorDialog
        └── CategoryEditorForm
```

### Tarjetas

#### `ActivityCard`

- `Card` con `surfaceContainerHigh`, forma `large` y toda la tarjeta clicable
  para editar.
- **Franja vertical de 6 dp** con el color de la actividad (como en Historial).
- Nombre en `titleMedium`, una línea con elipsis.
- Línea de categoría en `bodyMedium` / `onSurfaceVariant` **si tiene
  categoría** (pendiente de la duda bloqueante).
- Píldora **“Archivada”** en `secondaryContainer` / `onSecondaryContainer`,
  `labelSmall`.
- Acción **Archivar / Desarchivar** como `TextButton` de **48 dp**:
  - “Archivar” en `onSurfaceVariant`.
  - “Desarchivar” en `primary`.
- `animateItem()` para aparición, desaparición y recolocación; desactivado con
  `rememberReducedMotionEnabled()`.

#### `CategoryCard`

- Igual que `ActivityCard`, sin línea de categoría: franja, nombre, píldora y
  acción.

### Controles compartidos

- **`ShowArchivedSwitch`**: fila completa `toggleable` con `Role.Switch`,
  etiqueta a la izquierda y `Switch` con colores teal (`primary` / `onPrimary`).
  48 dp de alto táctil. 16 dp laterales.
- **`ListLoadingState`**: spinner centrado + texto.
- **`ListEmptyState`**: ícono `List` en círculo `primaryContainer` + texto,
  centrado.
- **`ColorPicker`**: mantiene la paleta y el API; se añade **área táctil de
  48 dp** alrededor del círculo de 40 dp y clave única por color en el
  `LazyRow`.

### Editores

- `AlertDialog` con forma `extraLarge` y fondo `surfaceContainerHigh`.
- Formulario extraído (`ActivityEditorForm` / `CategoryEditorForm`) para poder
  previsualizarlo.
- Campos `OutlinedTextField` con forma `medium`; error de nombre visible con
  `isError` + `supportingText` en color de error.
- Desplegable de categoría con **punto de color** por opción y “Sin categoría”
  sin punto.
- Sección “Color” + `ColorPicker`.
- **Guardar** como `Button` relleno primario; **Cancelar** como `TextButton`.

---

## 2. Cómo se ve cada estado

- **Carga**: el interruptor sigue visible; debajo, spinner + “Cargando…”,
  centrado, con 16 dp laterales y 88 dp abajo.
- **Vacío**: interruptor visible; debajo, círculo `primaryContainer` con ícono
  `List` + texto existente, centrado, con 16 dp laterales y 88 dp abajo.
- **Contenido**: tarjetas con 16 dp laterales, 12 dp entre ellas y 88 dp al
  final.
- El interruptor se mantiene visible en los tres estados para evitar saltos de
  layout.

---

## 3. Archivos

### Crear

- `ui/common/ShowArchivedSwitch.kt`
- `ui/common/ListLoadingState.kt`
- `ui/common/ListEmptyState.kt`
- `ui/activities/ActivityCard.kt`
- `ui/categories/CategoryCard.kt`

### Modificar

- `ui/activities/ActivitiesScreen.kt`
- `ui/categories/CategoriesScreen.kt`
- `ui/activities/ActivityEditorDialog.kt`
- `ui/categories/CategoryEditorDialog.kt`
- `ui/common/ColorPicker.kt`
- `res/values/strings.xml` (`activities_loading`, `categories_loading`;
  opcionalmente textos de vacío filtrado)

### No tocar

- `domain`, `data`, ViewModels, `ActivitiesUiState`, `CategoriesUiState`,
  eventos y pruebas existentes.
- **Excepción**: solo si se aprueba la opción A de la duda bloqueante.

---

## 4. Espaciado y claves

- **16 dp** laterales en interruptor, tarjetas, carga y vacío.
- **12 dp** entre tarjetas (`verticalArrangement = spacedBy(12.dp)`) y entre
  interruptor y primera tarjeta.
- **88 dp** al final de la lista y de los estados de carga/vacío.
- **Claves**:
  - Actividades: `"activity-${id}"`.
  - Categorías: `"category-${id}"`.
  - `id` es UUID y clave primaria; cada entidad aparece una sola vez en su
    lista, así que no hay duplicados. Se usa prefijo igualmente para dejar
    claro el tipo.
  - `ColorPicker`: `key = { _, color -> color }`; la paleta no tiene colores
    repetidos.
  - No hay cabeceras ni tipos mezclados en la misma `LazyColumn`.

---

## 5. Previews (claro y oscuro)

- `ActivityCard`: con categoría, archivada y nombre largo.
- `CategoryCard`: activa y archivada.
- `ShowArchivedSwitch`: encendido/apagado.
- `ListLoadingState` y `ListEmptyState`.
- `ActivitiesScreen`: contenido claro/oscuro (con `showArchived = true` para ver
  la píldora), carga y vacío.
- `CategoriesScreen`: contenido claro/oscuro, carga y vacío.
- `ActivityEditorForm` y `CategoryEditorForm`: claro/oscuro, uno con error de
  nombre.
- `ColorPicker`: claro/oscuro con el teal seleccionado.
- UUIDs fijos en los previews para que las claves sean estables.

---

## 6. Bloques propuestos (uno por commit)

1. **Base compartida**: `ShowArchivedSwitch`, `ListLoadingState`,
   `ListEmptyState`, mejora del `ColorPicker`, strings de carga y previews.
2. **Actividades**: `ActivityCard` + reescritura de `ActivitiesScreen` (FAB,
   interruptor, estados, espaciado y `animateItem`).
3. **Editor de actividad**: restyling, formulario extraído, desplegable con
   puntos de color y Guardar relleno.
4. **Categorías**: `CategoryCard` + reescritura de `CategoriesScreen`.
5. **Editor de categoría**: restyling, formulario extraído y Guardar relleno.

Cada bloque termina con:

```
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Se informa del resultado y se espera el “continúa”. Sin commits por parte del
agente.

---

## 7. Verificación

- Build + tests tras cada bloque (base actual: 143 pruebas, 0 fallos).
- Revisión de claves, espaciado y tamaños táctiles de 48 dp.
- Previews claro/oscuro de cada componente y pantalla.
- Sin dependencias nuevas, sin archivos de plan adicionales y sin tocar pruebas.

---

## 8. Dudas

### Bloqueante: nombre de la categoría en la tarjeta de actividad

`ActivitiesUiState` expone `activities: List<TrackedActivity>` (con
`categoryId`) y `editor: ActivityEditorState?` (con `categoryOptions`, pero
**solo mientras el editor está abierto** y filtrando archivadas). **No hay una
lista de categorías disponible cuando se muestra la lista**, así que hoy no se
puede resolver `categoryId -> nombre` sin cambiar estado/ViewModel.

Opciones:

- **A (recomendada, requiere permiso)**: añadir
  `categories: List<Category> = emptyList()` a `ActivitiesUiState` y combinar
  `categoryRepository.observeAll()` en `ActivitiesViewModel`. Es un dato de solo
  lectura para presentación; las pruebas existentes no afirman ese campo y no
  habría que tocarlas. Pero modifica estado y ViewModel, que hoy está prohibido.
- **B (respeta la restricción)**: mostrar una píldora neutra “Con categoría”
  cuando `categoryId != null`, sin el nombre; el nombre solo se vería en el
  editor.
- **C**: omitir la categoría en la tarjeta y dejarla solo en el editor.

No se empieza el Bloque 2 hasta que se elija A, B o C.

### Decisiones propuestas (confirmar o cambiar)

1. **Franja de 6 dp** en vez de punto, por coherencia con Historial.
2. **Archivar/Desarchivar con texto** (`TextButton` 48 dp), más claro que un
   ícono; no se añaden vectores nuevos.
3. **Ícono `List`** para el vacío de ambas pantallas; el texto diferencia.
4. **Interruptor en fila simple** con 16 dp laterales y switch teal, no dentro
   de una tarjeta tonal.
5. **Vacío filtrado**: si `showArchived = false`, usar “No hay actividades
   activas.” / “No hay categorías activas.” (2 strings nuevos); si está
   activado, el texto actual. ¿Se incluye?
6. **Sin crossfade entre carga/vacío/contenido**: solo se animan los elementos
   de la lista con `animateItem()`, que es lo pedido y evita animaciones
   decorativas.
7. **Error del editor** con `supportingText` del campo (visible y asociado), sin
   una caja de error adicional.
