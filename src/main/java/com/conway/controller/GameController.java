package com.conway.controller;

import com.conway.model.GameGrid;
import com.conway.patterns.PatternLibrary;
import javafx.animation.AnimationTimer;
import javafx.beans.property.*;

import java.io.File;
import java.io.IOException;

/**
 * Controlador principal de la simulación.
 *
 * Responsabilidades:
 *  1. Gestionar el loop de animación (AnimationTimer de JavaFX).
 *  2. Controlar la velocidad (generaciones por segundo).
 *  3. Exponer estado observable (Properties) para que la View pueda enlazarse.
 *  4. Manejar acciones del usuario: play, pause, reset, load pattern, save/load.
 *
 * El AnimationTimer llama a handle() cada frame (~60 fps).
 * Dentro acumulamos tiempo y avanzamos la simulación cuando corresponde
 * según el targetFps configurado.
 *
 *   handle()
 *     └─ si (elapsed ≥ stepInterval) → grid.step() → notify view
 */
public class GameController {

    // ── Modelo ────────────────────────────────────────────────────────────────

    private GameGrid grid;

    // ── Estado de la simulación ───────────────────────────────────────────────

    private final BooleanProperty  running    = new SimpleBooleanProperty(false);
    private final IntegerProperty  targetFps  = new SimpleIntegerProperty(10);
    private final BooleanProperty  editMode   = new SimpleBooleanProperty(false);
    private final BooleanProperty  toroidal   = new SimpleBooleanProperty(true);

    // ── Demo mode ─────────────────────────────────────────────────────────────

    private boolean demoMode   = false;
    private int     demoIndex  = 0;
    private long    demoTimer  = 0;
    private static final long DEMO_INTERVAL_NS = 5_000_000_000L; // 5 segundos por patrón
    private static final String[] DEMO_PATTERNS = {
        "Glider", "Pulsar", "Gosper Glider Gun", "LWSS", "Pentadecathlon",
        "Acorn", "R-pentomino", "Simkin Glider Gun"
    };

    // ── AnimationTimer ────────────────────────────────────────────────────────

    private AnimationTimer animationTimer;
    private long lastStepNano = 0;

    /** Callback que la View registra para saber cuándo redibujar */
    private Runnable onFrameCallback;

    // ── Constructor ───────────────────────────────────────────────────────────

    public GameController(int rows, int cols) {
        this.grid = new GameGrid(rows, cols);
        buildTimer();

        // Sincronizar propiedad toroidal con el modelo
        toroidal.addListener((obs, o, n) -> grid.setToroidal(n));
    }

    // ── AnimationTimer ────────────────────────────────────────────────────────

    private void buildTimer() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long nowNano) {

                // ── Demo mode: cambiar patrón cada N segundos ─────────────
                if (demoMode) {
                    if (demoTimer == 0) demoTimer = nowNano;
                    if (nowNano - demoTimer >= DEMO_INTERVAL_NS) {
                        nextDemoPattern();
                        demoTimer = nowNano;
                    }
                }

                // ── Avanzar simulación según velocidad configurada ─────────
                if (running.get()) {
                    long intervalNano = 1_000_000_000L / targetFps.get();
                    if (nowNano - lastStepNano >= intervalNano) {
                        grid.step();
                        lastStepNano = nowNano;
                    }
                }

                // ── Notificar a la View para redibujar ────────────────────
                if (onFrameCallback != null) onFrameCallback.run();
            }
        };
    }

    // ── Acciones del usuario ──────────────────────────────────────────────────

    public void play() {
        if (!running.get()) {
            running.set(true);
            lastStepNano = System.nanoTime();
        }
    }

    public void pause() {
        running.set(false);
    }

    public void togglePlayPause() {
        if (running.get()) pause(); else play();
    }

    public void step() {
        // Un solo paso manual (aunque esté pausado)
        grid.step();
    }

    public void reset() {
        pause();
        grid.clear();
        demoMode = false;
    }

    public void randomize() {
        pause();
        grid.randomize(0.30);
        play();
    }

    // ── Patrones ──────────────────────────────────────────────────────────────

    public void loadPattern(String name) {
        pause();
        PatternLibrary.placeCenter(grid, name);
        play();
    }

    public void placePatternAt(String name, int row, int col) {
        PatternLibrary.place(grid, name, row, col, true);
    }

    // ── Demo mode ─────────────────────────────────────────────────────────────

    public void startDemo() {
        demoMode  = true;
        demoIndex = 0;
        demoTimer = 0;
        loadDemoPattern();
        play();
    }

    public void stopDemo() {
        demoMode = false;
    }

    private void loadDemoPattern() {
        String name = DEMO_PATTERNS[demoIndex % DEMO_PATTERNS.length];
        grid.clear();
        PatternLibrary.placeCenter(grid, name);
    }

    private void nextDemoPattern() {
        demoIndex++;
        loadDemoPattern();
    }

    public boolean isDemoMode() { return demoMode; }

    // ── Guardar / Cargar ──────────────────────────────────────────────────────

    public void saveState(File file) throws IOException {
        grid.saveToFile(file);
    }

    public void loadState(File file) throws IOException {
        pause();
        grid.loadFromFile(file);
    }

    // ── Edición del tablero ───────────────────────────────────────────────────

    /**
     * Alterna el estado de la celda en (row, col).
     * Solo actúa si el editMode está activo.
     */
    public void toggleCell(int row, int col) {
        grid.toggleCell(row, col);
    }

    // ── Pan (desplazamiento del mapa) ─────────────────────────────────────────

    public void pan(int dRow, int dCol) {
        grid.pan(dRow, dCol);
    }

    // ── Resize del grid ───────────────────────────────────────────────────────

    /**
     * Redimensiona el grid.
     * Crea un nuevo GameGrid (el anterior se descarta).
     */
    public void resize(int rows, int cols) {
        pause();
        boolean wasToroidal = grid.isToroidal();
        this.grid = new GameGrid(rows, cols);
        this.grid.setToroidal(wasToroidal);
        toroidal.set(wasToroidal);
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /** Inicia el AnimationTimer (debe llamarse una sola vez al arrancar) */
    public void startRenderLoop() {
        animationTimer.start();
    }

    /** Detiene el AnimationTimer (al cerrar la app) */
    public void stopRenderLoop() {
        animationTimer.stop();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public GameGrid  getGrid()           { return grid;              }
    public boolean   isRunning()         { return running.get();     }
    public int       getTargetFps()      { return targetFps.get();   }
    public boolean   isEditMode()        { return editMode.get();    }

    public BooleanProperty  runningProperty()   { return running;   }
    public IntegerProperty  targetFpsProperty() { return targetFps; }
    public BooleanProperty  editModeProperty()  { return editMode;  }
    public BooleanProperty  toroidalProperty()  { return toroidal;  }

    public void setOnFrameCallback(Runnable cb) { this.onFrameCallback = cb; }
}
