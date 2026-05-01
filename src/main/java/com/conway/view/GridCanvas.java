package com.conway.view;

import com.conway.controller.GameController;
import com.conway.model.Cell;
import com.conway.model.GameGrid;
import com.conway.util.CellColorScheme;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;

/**
 * Canvas de renderizado del tablero.
 *
 * Decisiones de diseño:
 *  - Extiende Canvas de JavaFX: dibujo directo con GraphicsContext (GPU-acelerado).
 *  - Cellsize + panOffset permiten zoom y desplazamiento suave.
 *  - render() toma un snapshot del modelo para evitar race conditions.
 *  - Solo se dibujan las celdas visibles en viewport (culling por bounding box).
 *
 * Coordenadas:
 *   Canvas pixel (px, py) ↔ Grid cell (col, row) vía:
 *     col = (px - panX) / cellSize
 *     row = (py - panY) / cellSize
 */
public class GridCanvas extends Canvas {

    // ── Constantes ────────────────────────────────────────────────────────────

    private static final double MIN_CELL_SIZE =  2.0;
    private static final double MAX_CELL_SIZE = 64.0;
    private static final double ZOOM_FACTOR   =  1.1;

    // ── Referencias ───────────────────────────────────────────────────────────

    private final GameController   controller;
    private final CellColorScheme  colorScheme;

    // ── Estado del viewport ───────────────────────────────────────────────────

    /** Tamaño de celda en píxeles (controla el zoom) */
    private double cellSize = 12.0;

    /** Offset de desplazamiento (pan) en píxeles */
    private double panX = 0, panY = 0;

    // ── Drag state ────────────────────────────────────────────────────────────

    private double dragStartX, dragStartY;
    private double dragStartPanX, dragStartPanY;
    private boolean isDragging = false;
    private boolean isDrawing  = false;
    private Boolean drawValue  = null;  // qué valor estamos pintando (T/F)

    // ── Constructor ───────────────────────────────────────────────────────────

    public GridCanvas(GameController controller, CellColorScheme colorScheme) {
        this.controller  = controller;
        this.colorScheme = colorScheme;

        // Canvas redimensionable con el contenedor
        widthProperty() .addListener(e -> centerView());
        heightProperty().addListener(e -> centerView());

        attachMouseHandlers();
        attachScrollHandler();
    }

    // ── Renderizado ───────────────────────────────────────────────────────────

    /**
     * Dibuja el estado actual del grid.
     * Llamado cada frame desde el AnimationTimer.
     *
     * Estrategia de culling:
     *   Calculamos el rango de celdas visibles en el viewport
     *   y solo dibujamos esas, evitando iterar sobre el grid completo.
     */
    public void render() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        // Fondo
        gc.setFill(colorScheme.background());
        gc.fillRect(0, 0, w, h);

        GameGrid grid = controller.getGrid();
        Cell[][] snap = grid.snapshot();

        int rows = grid.getRows();
        int cols = grid.getCols();

        // ── Calcular rango visible (culling) ──────────────────────────────
        int startCol = Math.max(0, (int) (-panX / cellSize));
        int startRow = Math.max(0, (int) (-panY / cellSize));
        int endCol   = Math.min(cols, startCol + (int) (w / cellSize) + 2);
        int endRow   = Math.min(rows, startRow + (int) (h / cellSize) + 2);

        // ── Dibujar celdas ─────────────────────────────────────────────────
        for (int r = startRow; r < endRow; r++) {
            for (int c = startCol; c < endCol; c++) {
                Cell cell = snap[r][c];

                double px = panX + c * cellSize;
                double py = panY + r * cellSize;

                Color fill = colorScheme.colorFor(cell);
                gc.setFill(fill);
                gc.fillRect(px + 0.5, py + 0.5, cellSize - 1, cellSize - 1);
            }
        }

        // ── Líneas de cuadrícula (solo si celdas son suficientemente grandes) ──
        if (cellSize >= 8) {
            gc.setStroke(colorScheme.gridLine());
            gc.setLineWidth(0.5);

            for (int c = startCol; c <= endCol; c++) {
                double x = panX + c * cellSize;
                gc.strokeLine(x, 0, x, h);
            }
            for (int r = startRow; r <= endRow; r++) {
                double y = panY + r * cellSize;
                gc.strokeLine(0, y, w, y);
            }
        }
    }

    // ── Centrado ──────────────────────────────────────────────────────────────

    /** Centra el viewport en el grid */
    public void centerView() {
        GameGrid grid = controller.getGrid();
        double gridW  = grid.getCols() * cellSize;
        double gridH  = grid.getRows() * cellSize;
        panX = (getWidth()  - gridW) / 2.0;
        panY = (getHeight() - gridH) / 2.0;
    }

    // ── Zoom ──────────────────────────────────────────────────────────────────

    public void zoomIn()  { zoom(ZOOM_FACTOR,    getWidth() / 2, getHeight() / 2); }
    public void zoomOut() { zoom(1.0 / ZOOM_FACTOR, getWidth() / 2, getHeight() / 2); }

    /**
     * Aplica zoom centrado en el punto (cx, cy) del canvas.
     * Ajusta panX/panY para que el punto pivote no se mueva.
     */
    private void zoom(double factor, double cx, double cy) {
        double newSize = cellSize * factor;
        newSize = Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE, newSize));
        if (newSize == cellSize) return;

        double scale  = newSize / cellSize;
        panX  = cx - (cx - panX) * scale;
        panY  = cy - (cy - panY) * scale;
        cellSize = newSize;
    }

    // ── Handlers de mouse ─────────────────────────────────────────────────────

    private void attachMouseHandlers() {

        // Inicio de arrastre o dibujo
        setOnMousePressed(this::onMousePressed);

        // Movimiento (drag)
        setOnMouseDragged(this::onMouseDragged);

        // Fin de gesto
        setOnMouseReleased(e -> {
            isDragging = false;
            isDrawing  = false;
            drawValue  = null;
        });
    }

    private void onMousePressed(MouseEvent e) {
        if (e.getButton() == MouseButton.MIDDLE
                || (e.getButton() == MouseButton.PRIMARY && e.isAltDown())) {
            // Alt+Click o botón medio → iniciar pan
            isDragging    = true;
            dragStartX    = e.getX();
            dragStartY    = e.getY();
            dragStartPanX = panX;
            dragStartPanY = panY;

        } else if (e.getButton() == MouseButton.PRIMARY && controller.isEditMode()) {
            // Click izquierdo en modo edición → toggle celda
            isDrawing = true;
            int[] rc  = pixelToCell(e.getX(), e.getY());
            if (rc != null) {
                // Determinar el valor que vamos a "pintar" en este drag
                Cell current = controller.getGrid().getCell(rc[0], rc[1]);
                drawValue = !current.isAlive();  // lo opuesto al estado actual
                controller.toggleCell(rc[0], rc[1]);
            }
        }
    }

    private void onMouseDragged(MouseEvent e) {
        if (isDragging) {
            panX = dragStartPanX + (e.getX() - dragStartX);
            panY = dragStartPanY + (e.getY() - dragStartY);

        } else if (isDrawing && drawValue != null && controller.isEditMode()) {
            // Pintar celda mientras se arrastra
            int[] rc = pixelToCell(e.getX(), e.getY());
            if (rc != null) {
                Cell c = controller.getGrid().getCell(rc[0], rc[1]);
                // Solo cambiar si el estado actual difiere del valor objetivo
                if (c.isAlive() != drawValue) {
                    controller.toggleCell(rc[0], rc[1]);
                }
            }
        }
    }

    private void attachScrollHandler() {
        setOnScroll((ScrollEvent e) -> {
            if (e.isControlDown()) {
                // Ctrl+Scroll → zoom
                double factor = e.getDeltaY() > 0 ? ZOOM_FACTOR : 1.0 / ZOOM_FACTOR;
                zoom(factor, e.getX(), e.getY());
            } else {
                // Scroll normal → pan vertical
                panX += e.getDeltaX();
                panY += e.getDeltaY();
            }
            e.consume();
        });
    }

    // ── Coordenadas ───────────────────────────────────────────────────────────

    /**
     * Convierte coordenadas de pixel a (row, col) del grid.
     * @return int[]{row, col} o null si está fuera de rango.
     */
    private int[] pixelToCell(double px, double py) {
        int col = (int) ((px - panX) / cellSize);
        int row = (int) ((py - panY) / cellSize);
        GameGrid g = controller.getGrid();
        if (row < 0 || row >= g.getRows() || col < 0 || col >= g.getCols())
            return null;
        return new int[]{ row, col };
    }

    // ── Getters/Setters ───────────────────────────────────────────────────────

    public double getCellSize()         { return cellSize; }
    public void   setCellSize(double s) {
        cellSize = Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE, s));
    }
}
