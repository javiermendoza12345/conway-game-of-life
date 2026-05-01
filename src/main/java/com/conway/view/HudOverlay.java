package com.conway.view;

import com.conway.controller.GameController;
import com.conway.model.GameGrid;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * HUD (Heads-Up Display) superpuesto sobre el canvas.
 *
 * Muestra información contextual en pantalla:
 *   - Generación actual
 *   - Células vivas
 *   - Estado de la simulación
 *   - Modo demo activo
 *   - Indicador de modo edición
 *   - Atajos de teclado (corner)
 */
public class HudOverlay {

    private final GameController controller;

    public HudOverlay(GameController controller) {
        this.controller = controller;
    }

    /**
     * Dibuja el HUD sobre el GraphicsContext del canvas.
     * Debe llamarse DESPUÉS de render() del GridCanvas.
     */
    public void draw(GraphicsContext gc, double canvasW, double canvasH) {
        GameGrid grid = controller.getGrid();

        // ── Fondo semi-transparente en esquina superior-izquierda ─────────────
        gc.setFill(Color.rgb(0, 0, 0, 0.55));
        gc.fillRoundRect(12, 12, 220, controller.isDemoMode() ? 120 : 95, 10, 10);

        // ── Textos ────────────────────────────────────────────────────────────
        gc.setFill(Color.rgb(200, 220, 255));
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 13));

        double x = 22, y = 32;
        gc.fillText("Conway's Game of Life", x, y);

        gc.setFont(Font.font("Monospace", 11));
        gc.setFill(Color.rgb(150, 200, 150));

        y += 18;
        gc.fillText("Gen:     " + grid.getGeneration(), x, y);

        y += 16;
        gc.fillText("Vivas:   " + grid.getLiveCells(), x, y);

        y += 16;
        String statusText = controller.isRunning() ? "▶ Corriendo" : "⏸ Pausado";
        gc.setFill(controller.isRunning() ? Color.rgb(100, 230, 100) : Color.rgb(230, 200, 80));
        gc.fillText(statusText, x, y);

        y += 16;
        gc.setFill(stabilityColor(grid.getStability()));
        gc.fillText(stabilityText(grid.getStability()), x, y);

        if (controller.isDemoMode()) {
            y += 18;
            gc.setFill(Color.rgb(255, 180, 80));
            gc.setFont(Font.font("Monospace", FontWeight.BOLD, 11));
            gc.fillText("🎬 MODO DEMO ACTIVO", x, y);
        }

        // ── Indicador de modo edición (esquina superior derecha) ──────────────
        if (controller.isEditMode()) {
            gc.setFill(Color.rgb(0, 0, 0, 0.55));
            gc.fillRoundRect(canvasW - 160, 12, 148, 30, 8, 8);

            gc.setFill(Color.rgb(255, 220, 80));
            gc.setFont(Font.font("Monospace", FontWeight.BOLD, 12));
            gc.fillText("✏  MODO EDICIÓN", canvasW - 150, 32);
        }

        // ── Atajos de teclado (esquina inferior izquierda) ────────────────────
        drawKeyHints(gc, canvasH);
    }

    private void drawKeyHints(GraphicsContext gc, double canvasH) {
        gc.setFill(Color.rgb(0, 0, 0, 0.45));
        gc.fillRoundRect(12, canvasH - 90, 190, 78, 8, 8);

        gc.setFill(Color.rgb(120, 140, 160));
        gc.setFont(Font.font("Monospace", 10));

        double x = 20, y = canvasH - 72;
        gc.fillText("ESPACIO  →  Play/Pausa", x, y); y += 14;
        gc.fillText("R        →  Reiniciar",   x, y); y += 14;
        gc.fillText("→        →  Un paso",      x, y); y += 14;
        gc.fillText("Ctrl+Scroll → Zoom",       x, y); y += 14;
        gc.fillText("Alt+Drag    → Mover mapa", x, y);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Color stabilityColor(GameGrid.Stability s) {
        return switch (s) {
            case STABLE      -> Color.rgb(80,  160, 255);
            case OSCILLATING -> Color.rgb(255, 210, 80);
            case RUNNING     -> Color.rgb(150, 200, 150);
            default          -> Color.rgb(180, 180, 180);
        };
    }

    private String stabilityText(GameGrid.Stability s) {
        return switch (s) {
            case STABLE      -> "◉ Estable";
            case OSCILLATING -> "◎ Oscilando";
            case RUNNING     -> "◌ Activo";
            default          -> "? Calculando";
        };
    }
}
