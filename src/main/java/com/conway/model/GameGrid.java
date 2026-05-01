package com.conway.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo principal del tablero.
 *
 * Diseño de doble buffer:
 *   ┌─────────┐   computeNext()   ┌─────────┐
 *   │ current │ ─────────────────▶│  next   │
 *   └─────────┘                   └─────────┘
 *        ▲                              │
 *        └──────────── swap() ──────────┘
 *
 * Esto evita leer y escribir en la misma matriz simultáneamente,
 * garantizando que todas las células se evalúan con el mismo estado T.
 *
 * Soporte para bordes toroidales (wrap-around): el borde derecho conecta
 * con el izquierdo y el superior con el inferior, simulando un toroide.
 */
public class GameGrid {

    // ── Constantes ────────────────────────────────────────────────────────────

    /** Número máximo de generaciones para el historial de estabilidad */
    private static final int STABILITY_HISTORY = 10;

    // ── Estado del tablero ────────────────────────────────────────────────────

    private final int rows;
    private final int cols;

    /** Buffer activo (lo que se muestra) */
    private Cell[][] current;

    /** Buffer de siguiente generación (calculado en background) */
    private Cell[][] next;

    /** Modo toroidal: los bordes se conectan entre sí */
    private boolean toroidal = true;

    // ── Métricas ──────────────────────────────────────────────────────────────

    private long generation  = 0;
    private int  liveCells   = 0;

    /** Historial de conteos de células vivas para detectar estabilidad */
    private final List<Integer> liveHistory = new ArrayList<>();

    /** Tipo de estabilidad detectado */
    public enum Stability { RUNNING, STABLE, OSCILLATING, UNKNOWN }
    private Stability stability = Stability.RUNNING;

    // ── Desplazamiento del mapa (infinite scroll) ─────────────────────────────

    /** Offset lógico en X/Y para simular "infinite canvas" */
    private int offsetX = 0;
    private int offsetY = 0;

    // ── Constructor ───────────────────────────────────────────────────────────

    public GameGrid(int rows, int cols) {
        this.rows    = rows;
        this.cols    = cols;
        this.current = emptyGrid(rows, cols);
        this.next    = emptyGrid(rows, cols);
    }

    // ── Fábrica ───────────────────────────────────────────────────────────────

    private static Cell[][] emptyGrid(int r, int c) {
        Cell[][] g = new Cell[r][c];
        for (int i = 0; i < r; i++)
            for (int j = 0; j < c; j++)
                g[i][j] = Cell.dead();
        return g;
    }

    // ── Acceso a celdas ───────────────────────────────────────────────────────

    /**
     * Devuelve la célula en (row, col).
     * Con toroide: wraps automáticamente.
     * Sin toroide: fuera de rango → dead.
     */
    public Cell getCell(int row, int col) {
        if (toroidal) {
            row = Math.floorMod(row, rows);
            col = Math.floorMod(col, cols);
        } else {
            if (row < 0 || row >= rows || col < 0 || col >= cols)
                return Cell.dead();
        }
        return current[row][col];
    }

    /** Activa o desactiva una celda (interacción del usuario) */
    public void toggleCell(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) return;
        Cell c = current[row][col];
        current[row][col] = c.isAlive() ? Cell.dead() : Cell.alive();
        updateLiveCount();
    }

    /** Fuerza el estado de una celda (usado al cargar patrones) */
    public void setCell(int row, int col, boolean alive) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) return;
        current[row][col] = alive ? Cell.alive() : Cell.dead();
    }

    // ── Núcleo de simulación ──────────────────────────────────────────────────

    /**
     * Calcula la siguiente generación usando doble buffer.
     *
     * Complejidad: O(rows × cols) — evaluamos cada celda exactamente una vez.
     * Cada celda consulta sus 8 vecinos en O(1) con wrap aritmético.
     */
    public void step() {
        // Fase 1: calcular next (sin modificar current)
        int newLive = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int neighbors = countLiveNeighbors(r, c);
                next[r][c] = current[r][c].nextGeneration(neighbors);
                if (next[r][c].isAlive()) newLive++;
            }
        }

        // Fase 2: swap de buffers — O(1), solo intercambia referencias
        Cell[][] tmp = current;
        current = next;
        next    = tmp;

        liveCells  = newLive;
        generation++;

        // Actualizar historial de estabilidad
        updateStabilityHistory(newLive);
    }

    /**
     * Cuenta los vecinos vivos de la celda (r, c) en las 8 direcciones.
     * Inline loop para maximizar caché hit (acceso secuencial por filas).
     */
    private int countLiveNeighbors(int r, int c) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;  // ignorar la celda misma
                if (getCell(r + dr, c + dc).isAlive()) count++;
            }
        }
        return count;
    }

    // ── Estabilidad ───────────────────────────────────────────────────────────

    private void updateStabilityHistory(int liveCount) {
        liveHistory.add(liveCount);
        if (liveHistory.size() > STABILITY_HISTORY)
            liveHistory.remove(0);

        if (liveHistory.size() < STABILITY_HISTORY) {
            stability = Stability.RUNNING;
            return;
        }

        // ¿Completamente estable? Todos los valores iguales
        boolean allSame = liveHistory.stream().distinct().count() == 1;
        if (allSame) {
            stability = Stability.STABLE;
            return;
        }

        // ¿Oscilando? Patrón de período 2 (alternancia de 2 valores)
        boolean osc2 = true;
        for (int i = 2; i < liveHistory.size(); i++) {
            if (!liveHistory.get(i).equals(liveHistory.get(i - 2))) {
                osc2 = false;
                break;
            }
        }
        stability = osc2 ? Stability.OSCILLATING : Stability.RUNNING;
    }

    // ── Board management ──────────────────────────────────────────────────────

    /** Limpia todo el tablero */
    public void clear() {
        current    = emptyGrid(rows, cols);
        next       = emptyGrid(rows, cols);
        generation = 0;
        liveCells  = 0;
        stability  = Stability.RUNNING;
        liveHistory.clear();
    }

    /** Rellena aleatoriamente con la densidad dada (0.0 – 1.0) */
    public void randomize(double density) {
        clear();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (Math.random() < density)
                    current[r][c] = Cell.alive();
        updateLiveCount();
    }

    private void updateLiveCount() {
        int count = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (current[r][c].isAlive()) count++;
        liveCells = count;
    }

    // ── Serialización (guardar / cargar) ─────────────────────────────────────

    /**
     * Guarda el estado actual en formato RLE simplificado:
     * Línea 1: "rows cols generation"
     * Líneas siguientes: "r c age" por cada célula viva
     */
    public void saveToFile(File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.printf("%d %d %d%n", rows, cols, generation);
            for (int r = 0; r < rows; r++)
                for (int c = 0; c < cols; c++)
                    if (current[r][c].isAlive())
                        pw.printf("%d %d %d%n", r, c, current[r][c].getAge());
        }
    }

    /**
     * Carga un estado guardado con saveToFile().
     * No verifica dimensiones — el llamante debe asegurarse.
     */
    public void loadFromFile(File file) throws IOException {
        clear();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String header = br.readLine();
            // header: rows cols generation  (ignoramos rows/cols aquí)
            String[] parts = header.split(" ");
            generation = Long.parseLong(parts[2]);

            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.trim().split(" ");
                int r = Integer.parseInt(p[0]);
                int c = Integer.parseInt(p[1]);
                int a = Integer.parseInt(p[2]);
                if (r >= 0 && r < rows && c >= 0 && c < cols)
                    current[r][c] = Cell.alive(a);
            }
        }
        updateLiveCount();
    }

    // ── Desplazamiento (infinite scroll) ─────────────────────────────────────

    /**
     * Desplaza el contenido lógico del mapa.
     * Se implementa recolocando las células en el buffer con offset.
     */
    public void pan(int dRow, int dCol) {
        Cell[][] shifted = emptyGrid(rows, cols);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int nr = Math.floorMod(r + dRow, rows);
                int nc = Math.floorMod(c + dCol, cols);
                shifted[nr][nc] = current[r][c];
            }
        }
        current  = shifted;
        offsetX += dCol;
        offsetY += dRow;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int       getRows()       { return rows;       }
    public int       getCols()       { return cols;       }
    public long      getGeneration() { return generation; }
    public int       getLiveCells()  { return liveCells;  }
    public boolean   isToroidal()    { return toroidal;   }
    public Stability getStability()  { return stability;  }
    public int       getOffsetX()    { return offsetX;    }
    public int       getOffsetY()    { return offsetY;    }

    public void setToroidal(boolean t) { this.toroidal = t; }

    /** Copia de snapshot del buffer actual (para renderizado sin race condition) */
    public Cell[][] snapshot() {
        Cell[][] snap = new Cell[rows][cols];
        for (int r = 0; r < rows; r++)
            snap[r] = current[r].clone();
        return snap;
    }
}
