package com.conway.view;

import com.conway.controller.GameController;
import com.conway.util.CellColorScheme;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.control.ScrollPane;

/**
 * Vista raíz de la aplicación.
 *
 * Layout:
 *   ┌──────────────┬────────────────────────────┐
 *   │ ControlPanel │        GridCanvas          │
 *   │   (220px)    │      (expansible)          │
 *   └──────────────┴────────────────────────────┘
 *
 * Gestiona:
 *  - Instanciación y conexión de todos los componentes
 *  - Atajos de teclado globales
 *  - Loop de animación (delega al GridCanvas + HudOverlay)
 */
public class MainView extends HBox {

    // ── Configuración del grid ────────────────────────────────────────────────

    private static final int GRID_ROWS = 120;
    private static final int GRID_COLS = 120;

    // ── Componentes ───────────────────────────────────────────────────────────

    private final GameController  controller;
    private final CellColorScheme colorScheme;
    private final GridCanvas      gridCanvas;
    private final ControlPanel    controlPanel;
    private final HudOverlay      hud;

    // ── Constructor ───────────────────────────────────────────────────────────

    public MainView() {
        getStyleClass().add("main-view");

        // ── Crear shared objects ──────────────────────────────────────────────
        colorScheme  = new CellColorScheme();
        colorScheme.setTheme(CellColorScheme.Theme.PLASMA);
        controller   = new GameController(GRID_ROWS, GRID_COLS);
        hud          = new HudOverlay(controller);

        // ── Canvas (expansible) ───────────────────────────────────────────────
        gridCanvas   = new GridCanvas(controller, colorScheme);
        gridCanvas.heightProperty().bind(heightProperty());

        // ── Panel de control (envuelto en un ScrollPane para poder desplazar) ─
        controlPanel = new ControlPanel(controller, gridCanvas, colorScheme);
        ScrollPane controlScroll = new ScrollPane(controlPanel);
        controlScroll.getStyleClass().add("control-scroll");
        controlScroll.setFitToWidth(true);
        controlScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        controlScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        controlScroll.setPrefWidth(220);
        controlScroll.setMinWidth(200);

        // ── Layout ────────────────────────────────────────────────────────────
        HBox.setHgrow(gridCanvas, Priority.ALWAYS);
        // Bind del ancho del canvas al ancho total menos el ancho real del controlScroll
        gridCanvas.widthProperty().bind(widthProperty().subtract(controlScroll.widthProperty()));
        getChildren().addAll(controlScroll, gridCanvas);

        // ── Registrar callback de frame en el controller ──────────────────────
        controller.setOnFrameCallback(this::onFrame);

        // ── Atajos de teclado ─────────────────────────────────────────────────
        // Los atajos se registran en sceneProperty para que estén disponibles
        // en cuanto se adjunte la escena
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
            }
        });

        // ── Cargar patrón inicial (Gosper Glider Gun) ─────────────────────────
        controller.loadPattern("Gosper Glider Gun");
    }

    // ── Loop de renderizado ───────────────────────────────────────────────────

    /**
     * Llamado cada frame por el AnimationTimer del controller.
     * Renderiza el grid y luego superpone el HUD.
     */
    private void onFrame() {
        gridCanvas.render();
        hud.draw(gridCanvas.getGraphicsContext2D(),
                 gridCanvas.getWidth(),
                 gridCanvas.getHeight());
        controlPanel.updateStats();
    }

    /** Inicia el AnimationTimer (llamar una vez después de que el stage sea visible) */
    public void startRenderLoop() {
        controller.startRenderLoop();
        // Centrar la vista inicial
        gridCanvas.widthProperty().addListener((obs, o, n) -> gridCanvas.centerView());
        gridCanvas.centerView();
    }

    // ── Atajos de teclado ─────────────────────────────────────────────────────

    private void handleKey(KeyEvent e) {
        switch (e.getCode()) {
            case SPACE -> {
                controller.togglePlayPause();
                e.consume();
            }
            case R -> {
                if (e.isControlDown()) {
                    controller.randomize();
                } else {
                    controller.reset();
                }
                e.consume();
            }
            case RIGHT -> {
                controller.pause();
                controller.step();
                e.consume();
            }
            case PLUS, EQUALS -> {
                gridCanvas.zoomIn();
                e.consume();
            }
            case MINUS -> {
                gridCanvas.zoomOut();
                e.consume();
            }
            case HOME -> {
                gridCanvas.centerView();
                e.consume();
            }
            case E -> {
                // Toggle edit mode
                controller.editModeProperty().set(!controller.isEditMode());
                e.consume();
            }
            case D -> {
                // Demo mode
                if (controller.isDemoMode()) controller.stopDemo();
                else controller.startDemo();
                e.consume();
            }
            default -> { /* Ignorar otras teclas */ }
        }
    }
}
