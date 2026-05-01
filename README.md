# Conway's Game of Life — Java 17 + JavaFX

Implementación completa del Juego de la Vida de Conway con interfaz gráfica JavaFX,
arquitectura MVC limpia, doble buffer, patrones clásicos y múltiples funcionalidades avanzadas.

---

## Requisitos

| Herramienta | Versión mínima |
|-------------|---------------|
| Java JDK    | 17            |
| Maven       | 3.8+          |

> **No necesitas instalar JavaFX por separado.** Maven descarga todo automáticamente.

---

## Compilar y ejecutar

```bash
# 1. Entrar al proyecto
cd conway

# 2. Compilar
mvn compile

# 3. Ejecutar directamente con Maven (recomendado)
mvn javafx:run

# 4. Alternativamente: crear un fat-JAR y ejecutarlo
mvn package
java -jar target/conway-game-of-life-1.0.0-shaded.jar
```

---

## Controles

### Teclado
| Tecla         | Acción                        |
|---------------|-------------------------------|
| `ESPACIO`     | Play / Pausa                  |
| `→`           | Un paso manual                |
| `R`           | Reiniciar (limpiar tablero)   |
| `Ctrl+R`      | Tablero aleatorio             |
| `E`           | Toggle modo edición           |
| `D`           | Toggle modo demo              |
| `+` / `-`     | Zoom in / out                 |
| `HOME`        | Centrar vista                 |

### Mouse
| Gesto                  | Acción                     |
|------------------------|----------------------------|
| Click izquierdo        | Toggle celda (modo edición)|
| Arrastre izquierdo     | Pintar celdas en drag      |
| Alt + arrastre         | Mover el mapa (pan)        |
| Botón medio + arrastre | Mover el mapa (pan)        |
| Ctrl + Scroll          | Zoom in/out                |
| Scroll                 | Desplazamiento             |

---

## Funcionalidades

### Simulación
- **Doble buffer** O(n): calcula la siguiente generación sin modificar el estado actual
- **Bordes toroidales**: el borde derecho conecta con el izquierdo (opcional)
- **Velocidad ajustable**: 1–60 generaciones por segundo con slider
- **Paso manual**: avanza una generación exacta con `→`

### Patrones clásicos incluidos
| Categoría    | Patrones                                          |
|--------------|---------------------------------------------------|
| Still lifes  | Block, Beehive, Loaf                              |
| Oscillators  | Blinker, Toad, Beacon, Pulsar, Pentadecathlon     |
| Spaceships   | Glider, LWSS, MWSS                               |
| Guns         | Gosper Glider Gun, Simkin Glider Gun             |
| Methuselahs  | R-pentomino, Acorn, Diehard                      |

### Visualización
- **Colores dinámicos** según la edad de cada célula (6 paletas: Plasma, Classic, Ocean, Fire, Neon, Mono)
- **HUD en pantalla**: generación, células vivas, estado, atajos de teclado
- **Indicador de estabilidad**: detecta si el sistema está estable, oscilando o activo

### Modo Demo
El modo demo carga automáticamente patrones famosos cada 5 segundos, mostrando la evolución de cada uno. Actívalo con el botón "🎬 Modo Demo" o con la tecla `D`.

### Guardar / Cargar
Los estados se guardan en formato `.cgol` (texto plano):
```
80 120 1542          ← filas cols generación
15 30 8              ← fila col edad  (por cada célula viva)
...
```

### Mapa desplazable
El mapa es "infinito" mediante desplazamiento con wrap-around. El offset acumulado se muestra en las estadísticas.

---

## Arquitectura

```
src/main/java/com/conway/
├── ConwayApp.java              ← Entry point JavaFX
├── model/
│   ├── Cell.java               ← Estado de celda (viva/muerta + edad)
│   └── GameGrid.java           ← Tablero con doble buffer
├── controller/
│   └── GameController.java     ← Loop AnimationTimer + acciones
├── patterns/
│   └── PatternLibrary.java     ← Catálogo de patrones clásicos
├── view/
│   ├── MainView.java           ← Layout raíz + atajos de teclado
│   ├── GridCanvas.java         ← Renderizado + interacción mouse
│   ├── ControlPanel.java       ← Sidebar con todos los controles
│   └── HudOverlay.java         ← HUD superpuesto sobre el canvas
└── util/
    └── CellColorScheme.java    ← Paletas de color dinámicas
```

### Decisiones clave de diseño

**Doble buffer**: `GameGrid` mantiene dos matrices `current` y `next`. El método `step()` calcula toda la siguiente generación en `next` sin tocar `current`, luego hace swap de referencias en O(1). Esto garantiza que todas las células se evalúan con el mismo estado temporal T.

**Culling**: `GridCanvas.render()` calcula el rango de celdas visibles en el viewport y solo dibuja esas, evitando iterar las 9.600 celdas completas cuando el grid está zoomed in.

**AnimationTimer**: Se usa el `AnimationTimer` de JavaFX (callbacks a ~60fps) pero la simulación solo avanza cuando ha pasado el intervalo calculado de `1_000_000_000 / targetFps` nanosegundos. Esto desacopla el FPS visual del FPS de simulación.

**Cell age**: Cada célula guarda cuántas generaciones consecutivas lleva viva. Este valor se usa para interpolar el color en la paleta, creando el efecto visual de "envejecimiento".

**Properties observables**: El controlador expone `BooleanProperty` e `IntegerProperty` que la vista enlaza directamente con `bind()` y `bindBidirectional()`, eliminando código de sincronización manual.
# conway-game-of-life
