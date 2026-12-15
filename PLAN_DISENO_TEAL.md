# Plan — Sistema de diseño teal (paso 1)

He leído el tema actual (`Color.kt`, `Theme.kt`, `Type.kt`), el `ColorPicker` y sus usos. Confirmo que no hay pruebas que referencien `DEFAULT_COLOR`, `ColorOptions`, `Purple40/80` ni `dynamicColor`, así que el paso 1 no toca pruebas ni lógica. Aquí va el plan; no he escrito código.

## 1. Paleta y contraste

Método: contraste WCAG 2.1 (luminancia relativa) sobre los pares de texto principal.

### Tema claro

| Rol | Hex |
|---|---|
| primary | `#0D9488` |
| onPrimary | `#00201C` |
| primaryContainer | `#A6F2E6` |
| onPrimaryContainer | `#003730` |
| inversePrimary | `#2DD4BF` |
| secondary | `#4A635F` |
| onSecondary | `#FFFFFF` |
| secondaryContainer | `#CCE8E3` |
| onSecondaryContainer | `#0B201C` |
| tertiary | `#3E6374` |
| onTertiary | `#FFFFFF` |
| tertiaryContainer | `#C1E8FA` |
| onTertiaryContainer | `#001F2A` |
| error | `#BA1A1A` |
| onError | `#FFFFFF` |
| errorContainer | `#FFDAD6` |
| onErrorContainer | `#410002` |
| background | `#F4FBF9` |
| onBackground | `#171D1B` |
| surface | `#F4FBF9` |
| onSurface | `#171D1B` |
| surfaceVariant | `#DCE5E2` |
| onSurfaceVariant | `#3F4946` |
| surfaceTint | `#0D9488` |
| outline | `#6F7977` |
| outlineVariant | `#BEC9C6` |
| inverseSurface | `#2B3230` |
| inverseOnSurface | `#ECF2F0` |
| surfaceContainerLowest / Low / / High / Highest | `#FFFFFF` / `#EEF6F3` / `#E8F1EE` / `#E2EBE8` / `#DCE5E2` |
| surfaceDim / surfaceBright | `#D4DDDA` / `#F4FBF9` |
| scrim | `#000000` |

Contraste de textos principales (claro):

| Par | Ratio |
|---|---|
| onBackground / background | ≈ 16.3:1 |
| onSurface / surface | ≈ 16.3:1 |
| onSurfaceVariant / surfaceVariant | ≈ 7.3:1 |
| onPrimary / primary | ≈ 4.6:1 |
| onSecondary / secondary | ≈ 6.5:1 |
| onError / error | ≈ 6.5:1 |

### Tema oscuro (superficies con matiz teal, no negro puro)

| Rol | Hex |
|---|---|
| primary | `#2DD4BF` |
| onPrimary | `#00312C` |
| primaryContainer | `#005046` |
| onPrimaryContainer | `#9CF2E6` |
| inversePrimary | `#0D9488` |
| secondary | `#B1CCC7` |
| onSecondary | `#1B3531` |
| secondaryContainer | `#334B47` |
| onSecondaryContainer | `#CCE8E3` |
| tertiary | `#A6CCDF` |
| onTertiary | `#063544` |
| tertiaryContainer | `#264C5B` |
| onTertiaryContainer | `#C1E8FA` |
| error | `#FFB4AB` |
| onError | `#690005` |
| errorContainer | `#93000A` |
| onErrorContainer | `#FFDAD6` |
| background | `#0E1514` |
| onBackground | `#DCE5E2` |
| surface | `#0E1514` |
| onSurface | `#DCE5E2` |
| surfaceVariant | `#3F4946` |
| onSurfaceVariant | `#BEC9C6` |
| surfaceTint | `#2DD4BF` |
| outline | `#899390` |
| outlineVariant | `#3F4946` |
| inverseSurface | `#DCE5E2` |
| inverseOnSurface | `#2B3230` |
| surfaceContainerLowest / Low / / High / Highest | `#090F0E` / `#131B19` / `#171F1D` / `#212A28` / `#2B3532` |
| surfaceDim / surfaceBright | `#0E1514` / `#343D3B` |
| scrim | `#000000` |

Contraste de textos principales (oscuro):

| Par | Ratio |
|---|---|
| onBackground / background | ≈ 14.4:1 |
| onSurface / surface | ≈ 14.4:1 |
| onSurfaceVariant / surfaceVariant | ≈ 5.5:1 |
| onPrimary / primary | ≈ 7.6:1 |
| onSecondary / secondary | ≈ 7.7:1 |
| onError / error | > 7:1 |

Nota de diseño: con `primary = #0D9488`, blanco encima da ≈ 3.7:1 (no cumple 4.5 para texto normal). Por eso `onPrimary` es un teal muy oscuro (`#00201C`) y así el botón relleno cumple ≥4.5. En oscuro `onPrimary` es oscuro sobre el teal claro. Es una decisión de identidad; la marco como duda (abajo).

## 2. Escala tipográfica

Familia del sistema (sin añadir fuentes al APK). Jerarquía con títulos en negrita y `fontFeatureSettings = "tnum"` (dígitos tabulares) en los estilos numéricos:

| Estilo | Tamaño / línea | Peso | tnum | Uso previsto |
|---|---|---|---|---|
| displayLarge | 57 / 64 | Bold | sí | cronómetro grande |
| displayMedium | 45 / 52 | Bold | sí | tiempos hero |
| displaySmall | 36 / 44 | Bold | sí | total grande |
| headlineLarge | 32 / 40 | SemiBold | sí | cabecera de sección |
| headlineMedium | 28 / 36 | SemiBold | sí | total semanal |
| headlineSmall | 24 / 32 | SemiBold | sí | títulos de tarjeta |
| titleLarge | 22 / 28 | Bold | sí | título de pantalla |
| titleMedium | 16 / 24 | SemiBold | sí | filas/encabezados |
| titleSmall | 14 / 20 | Medium | no | subtítulos |
| bodyLarge | 16 / 24 | Normal | no | texto base |
| bodyMedium | 14 / 20 | Normal | no | secundario |
| bodySmall | 12 / 16 | Normal | no | metadatos suaves |
| labelLarge | 14 / 20 | Medium | no | botones |
| labelMedium | 12 / 16 | Medium | no | chips/etiquetas |
| labelSmall | 11 / 16 | Medium | no | "Archivada", ayudas |

Dígitos tabulares: se aplican en `display*`, `headline*` y `titleLarge/Medium`, que son donde aparecen cronómetros, totales y duraciones. No altera el texto alfabético.

## 3. Formas y espaciado

Formas (`Shapes`): escala consistente y redondeada.
- extraSmall `4dp`, small `8dp`, medium `12dp`, large `16dp`, extraLarge `24dp`.

Espaciado (`Spacing`), múltiplos de 4 con 16 como base:
- `xxs 4`, `xs 8`, `sm 12`, `base 16`, `lg 24`, `xl 32`, `xxl 48` (dp).
- Se expone como `object Spacing` en `ui/theme` (sin CompositionLocal para mantenerlo simple; se puede migrar después si hiciera falta).

## 4. Paleta de actividades/categorías (armónica con teal)

Se usa solo como acentos (puntos y barras), pensada para verse bien sobre superficies claras y oscuras (tonos medios). Los colores ya guardados en la BD no se migran ni se tocan.

Propuesta (8 colores), con teal de marca como primero:
1. `#0D9488` Teal (marca)
2. `#22C55E` Verde
3. `#06B6D4` Cian
4. `#3B82F6` Azul
5. `#8B5CF6` Violeta
6. `#EC4899` Rosa
7. `#F97316` Naranja
8. `#EF4444` Rojo

`DEFAULT_COLOR` pasaría a `0xFF0D9488` (afecta solo a nuevas actividades/categorías; los valores existentes no cambian). Alternativa: 10 colores añadiendo `#6366F1` (índigo) y `#EAB308` (ámbar); el ámbar tiene poco contraste sobre fondo claro, así que lo dejaría fuera salvo que lo quieras.

## 5. Archivos a crear / modificar

- **Modificar `ui/theme/Color.kt`**: sustituir tokens púrpura por tokens teal (primary/onPrimary/containers/surface/outline/error… en claro y oscuro). Eliminar `Purple40/80/...` (sin usos fuera del tema).
- **Modificar `ui/theme/Theme.kt`**: `lightColorScheme`/`darkColorScheme` completos con todos los roles; pasar `shapes = Shapes` y `typography = Typography`; **desactivar color dinámico** (quitar la rama `dynamicDark/LightColorScheme`, el parámetro `dynamicColor` y el import de `Build`/`LocalContext`).
- **Modificar `ui/theme/Type.kt`**: `Typography` completa con la escala y `tnum`.
- **Crear `ui/theme/Shape.kt`**: `Shapes(...)`.
- **Crear `ui/theme/Spacing.kt`**: `object Spacing`.
- **Modificar `ui/common/ColorPicker.kt`**: nueva `ColorOptions` y `DEFAULT_COLOR`; opcionalmente swatch 40dp y anillo de selección con `primary` (sin cambiar la lógica de selección).

No se toca `domain`, `data`, ViewModels, estados, eventos, ni pruebas.

## 6. Cómo verificaré la apariencia en ambos temas

1. `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` en verde (143 pruebas, sin cambios).
2. Añadir a los previews existentes variantes `@Preview(uiMode = UI_MODE_NIGHT_YES)` para ver claro/oscuro sin emulador (los previews actuales siguen usando `RitmoControlTheme`).
3. En emulador: activar/desactivar modo oscuro del sistema y comprobar que **no** cambian los colores con el fondo de pantalla (dinámico desactivado) y que la identidad teal se mantiene.
4. Layout Inspector para muestrear `background/surface/surfaceVariant/primary` y confirmar hex.
5. Verificación de contraste con un pequeño cálculo WCAG offline (la tabla de arriba) para los pares on/background, on/surface, onSurfaceVariant/surfaceVariant, on/primary, on/secondary, on/error.

## 7. Dudas (para aprobar antes de codificar)

1. **`onPrimary` oscuro vs blanco**: propongo `onPrimary = #00201C` para cumplir 4.5:1. ¿Prefieres blanco aunque quede en ≈3.7:1 (válido solo para texto grande/negrita)?
2. **Color dinámico**: lo elimino del todo (parámetro fuera). ¿Ok, o lo dejo como parámetro con valor por defecto `false`?
3. **Actividades**: 8 colores (propuesta) o 10 con índigo/ámbar. ¿Y cambiar `DEFAULT_COLOR` a teal te parece bien (solo nuevas entradas)?
4. **Fuente**: mantener la del sistema (recomendado, soporta `tnum`). ¿Quieres una fuente empaquetada tipo Inter?
5. **Terciario**: lo dejo analógico teal-azulado. ¿Prefieres un acento cálido (coral/ámbar) para diferenciar acciones?
6. **Spacing**: `object Spacing` simple. ¿Ok o lo quieres vía `CompositionLocal` desde ya?

---

# Esquema de rediseño del resto (un commit por paso, compilando y funcionando en cada uno)

1. **Cronómetro** (`TimerScreen`): tiempo en `displayLarge` tabular, tarjeta de sesión activa con `primaryContainer`, botón principal relleno teal, estados vacío/cargando con `Spacing` y `Shapes`. Sin tocar ViewModel.
2. **Resumen** (`SummaryScreen`/filas/chips): total en `headlineMedium` tabular, chips con `secondaryContainer` seleccionado, filas con barras al `tertiary`/color de categoría, "Sin categoría" con `outline`. Reutiliza el tema.
3. **Historial** (`HistoryScreen`/diálogos): agrupación por día con `surfaceContainer`, totales tabulares, editor con campos `outlined` y `large` shape; acciones destructivas en `error`.
4. **Actividades y Categorías** (listas + editores): tarjetas `surfaceContainerHigh`, indicador de color circular, `FilterChip`/`Switch` de archivadas, editor con `ColorPicker` nuevo y vista previa del color.
5. **Navegación e íconos**: `NavigationBar` con indicador `secondaryContainer`, íconos `material-icons` coherentes, estados seleccionados teal.
6. **Animaciones**: transiciones de contenido (`AnimatedContent`/`Crossfade`) al cambiar de pestaña/semana/modo, `animateContentSize` en listas y pulso del cronómetro activo; respetar reduce-motion del sistema.

¿Apruebas este plan (y decisiones de las dudas) para que implemente el paso 1?
