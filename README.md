# RitmoControl

App Android personal para registrar con un cronómetro el tiempo que dedico a mis actividades diarias y ver en qué se me va la semana.


## Funcionalidades

- **Actividades:** crear, editar nombre y color, archivar y desarchivar.
- **Categorías (opcionales):** agrupan actividades, por ejemplo *Estudio*, *Deporte* o *Entretenimiento*.
- **Cronómetro:** iniciar y detener con un toque. Solo hay una actividad activa a la vez; al iniciar otra, la anterior se detiene. Muestra el tiempo de la sesión y el **total de hoy** de cada actividad, y sigue correcto aunque se cierre la app.
- **Historial:** registros agrupados por día con su total, edición, borrado con confirmación y registro manual para cuando olvido iniciar el cronómetro.
- **Resumen semanal:** de lunes a domingo, por actividad o por categoría, con tiempo, número de registros, porcentaje y barras. Permite navegar entre semanas.
- **Tema teal** en modo claro y oscuro, con ícono adaptable.

## Capturas de pantalla

| Cronómetro | Historial | Resumen por actividad |
|--|---|---|
| ![cronometro.jpeg](docs/screenshots/cronometro.jpeg) | ![historial.jpeg](docs/screenshots/historial.jpeg) | ![resumen.jpeg](docs/screenshots/resumen.jpeg) |

| Resumen por categoría | Actividades | Modo oscuro |
|---|---|---|
| ![resumen-categorias.jpeg](docs/screenshots/resumen-categorias.jpeg) | ![actividades.jpeg](docs/screenshots/actividades.jpeg) | ![categorias.jpeg](docs/screenshots/categorias.jpeg) |

## Tecnologías

| Área | Qué se usó |
|---|---|
| Lenguaje y plataforma | Kotlin 2.2.10, Android (minSdk 26), AGP 9.3.3, Gradle 9.5.0 |
| Interfaz | Jetpack Compose, Material 3 y Navigation Compose |
| Base de datos | SQLite (local) con Room 2.8.5, KSP, esquemas exportados y migraciones |
| Inyección de dependencias | Hilt 2.61 |
| Asincronía | Corrutinas, Flow y StateFlow |
| Fechas y horas | `java.time` (Instant, ZoneId, Clock) |
| Pruebas | JUnit, coroutines-test, Robolectric y `MigrationTestHelper` de Room |

## Arquitectura

**MVVM con patrón Repository**, en un solo módulo y organizado por capas:

```
com.faustino.ritmocontrol/
├── data/
│   ├── local/        entidades, DAOs, base de datos y migraciones
│   └── repository/   implementaciones de los repositorios
├── domain/           modelos, interfaces de repositorio y lógica pura
├── di/               módulos de Hilt
└── ui/
    ├── timer/        cronómetro
    ├── history/      historial
    ├── summary/      resumen semanal
    ├── activities/   actividades
    ├── categories/   categorías
    ├── common/       componentes y utilidades compartidos
    └── theme/        colores, tipografía, formas y espaciado
```

- `domain` **no depende de Android ni de Room**, así que los cálculos se prueban sin emulador.
- Cada pantalla tiene un **estado único** (`StateFlow`) y **eventos**; los Composables no acceden a los datos.
- El reloj y la zona horaria se **inyectan**, lo que permite probar con un reloj falso.

## Decisiones técnicas

- Las horas se guardan en **UTC** y se truncan a segundos.
- El tiempo transcurrido se calcula como `ahora - inicio`, **sin contadores**, y por eso sobrevive al cierre de la app.
- La **entrada activa única** y el **rechazo de solapamientos** se aplican dentro de una transacción de Room.
- Un registro que cruza la medianoche cuenta en cada día solo por la parte que le corresponde.
- Los datos no se borran, se **archivan**, y las claves foráneas usan `RESTRICT`.
- La base pasó de la versión 1 a la 2 con una **migración manual**, sin `fallbackToDestructiveMigration`, verificada con una prueba contra el esquema exportado.

## Pruebas

El proyecto tiene **144 pruebas unitarias**: cálculo de días y totales, validaciones, ViewModels, repositorios con Room en memoria y la migración de la base de datos.

```bash
./gradlew :app:testDebugUnitTest
```

## Cómo ejecutarlo

1. Clona el repositorio y ábrelo con **Android Studio**.
2. Espera a que Gradle sincronice.
3. Ejecuta la app en un emulador o en un dispositivo con Android 8.0 (API 26) o superior.

```bash
git clone https://github.com/AlexanderFtn06/RitmoControl.git
```

## Proceso de desarrollo

Lo construí por fases (base, actividades, cronómetro, historial, resumen, categorías y rediseño), con una rama por fase y varios commits por rama. Para cada paso se definía primero un plan, se revisaba y luego se implementaba, comprobando el resultado en el celular. Usé asistentes de IA (OpenCode y Claude) como apoyo, y revisé y probé cada cambio.

## Ideas para más adelante

- Metas semanales y rachas.
- Comparación con la semana anterior.
- Notificación mientras corre el cronómetro.
- Sincronización con una API en Spring Boot.

