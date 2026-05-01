package com.conway.view;

import com.conway.controller.GameController;
import com.conway.model.GameGrid;
import com.conway.patterns.PatternLibrary;
import com.conway.util.CellColorScheme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

/**
 * Panel de controles lateral.
 *
 * Organizado en secciones colapsables:
 *   1. Playback  (play/pause/step/reset)
 *   2. Velocidad (slider FPS)
 *   3. Edición   (toggle edit mode, zoom)
 *   4. Patrones  (dropdown + cargar)
 *   5. Config    (toroidal, tema de color)
 *   6. Demo mode
 *   7. Guardar/Cargar
 *   8. Estadísticas (generación, células vivas, estabilidad)
 */
public class ControlPanel extends VBox {

    // ── Referencias ───────────────────────────────────────────────────────────

    private final GameController  controller;
    private final GridCanvas      canvas;
    private final CellColorScheme colorScheme;

    // ── Labels dinámicos ──────────────────────────────────────────────────────

    private final Label lblGeneration = new Label("0");
    private final Label lblLiveCells  = new Label("0");
    private final Label lblStability  = new Label("Running");
    private final Label lblOffset     = new Label("(0, 0)");
    private final Label lblFps        = new Label("10 gen/s");

    // ── Constructor ───────────────────────────────────────────────────────────

    public ControlPanel(GameController controller, GridCanvas canvas,
                        CellColorScheme colorScheme) {
        this.controller  = controller;
        this.canvas      = canvas;
        this.colorScheme = colorScheme;

        getStyleClass().add("control-panel");
        setPadding(new Insets(12));
        setSpacing(10);
        setPrefWidth(220);
        setMinWidth(200);

        build();
    }

    // ── Construcción de la UI ─────────────────────────────────────────────────

    private void build() {
        getChildren().addAll(
            sectionTitle("⏯  PLAYBACK"),
            buildPlaybackRow(),
            sep(),

            sectionTitle("⚡  VELOCIDAD"),
            buildSpeedRow(),
            sep(),

            sectionTitle("✏  EDICIÓN"),
            buildEditRow(),
            sep(),

            sectionTitle("🧩  PATRONES"),
            buildPatternsRow(),
            sep(),

            sectionTitle("⚙  CONFIGURACIÓN"),
            buildConfigRow(),
            sep(),

            sectionTitle("🎬  DEMO / GUARDAR"),
            buildDemoSaveRow(),
            sep(),

            sectionTitle("📊  ESTADÍSTICAS"),
            buildStatsPane(),

            // Relleno flexible para empujar todo hacia arriba
            new Region() {{ VBox.setVgrow(this, Priority.ALWAYS); }}
        );
    }

    // ── Sección Playback ──────────────────────────────────────────────────────

    private HBox buildPlaybackRow() {
        Button btnPlay   = iconBtn("▶", "Iniciar/Pausar simulación");
        Button btnStep   = iconBtn("⏭", "Un paso manual");
        Button btnReset  = iconBtn("⏹", "Detener y limpiar");
        Button btnRandom = iconBtn("🎲", "Aleatorio 30%");

        btnPlay.setOnAction(e -> controller.togglePlayPause());
        btnStep.setOnAction(e -> { controller.pause(); controller.step(); });
        btnReset.setOnAction(e -> controller.reset());
        btnRandom.setOnAction(e -> controller.randomize());

        // Sincronizar texto del botón play con estado
        controller.runningProperty().addListener((obs, o, n) ->
            btnPlay.setText(n ? "⏸" : "▶")
        );

        HBox row = new HBox(4, btnPlay, btnStep, btnReset, btnRandom);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ── Sección Velocidad ─────────────────────────────────────────────────────

    private VBox buildSpeedRow() {
        Slider slider = new Slider(1, 60, controller.getTargetFps());
        slider.setShowTickLabels(false);
        slider.setMajorTickUnit(10);
        slider.setBlockIncrement(1);

        // Bidireccional: slider ↔ controller
        controller.targetFpsProperty().bind(slider.valueProperty());

        slider.valueProperty().addListener((obs, o, n) ->
            lblFps.setText(String.format("%d gen/s", n.intValue()))
        );

        HBox row = new HBox(6, new Label("Lento"), slider, new Label("Rápido"));
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(slider, Priority.ALWAYS);

        return new VBox(4, row, lblFps);
    }

    // ── Sección Edición ───────────────────────────────────────────────────────

    private VBox buildEditRow() {
        ToggleButton toggleEdit = new ToggleButton("✏ Editar celdas");
        toggleEdit.getStyleClass().add("toggle-btn");
        toggleEdit.selectedProperty().bindBidirectional(controller.editModeProperty());

        Button btnZoomIn  = iconBtn("🔍+", "Zoom in");
        Button btnZoomOut = iconBtn("🔍-", "Zoom out");
        Button btnCenter  = iconBtn("⊙", "Centrar vista");

        btnZoomIn .setOnAction(e -> canvas.zoomIn());
        btnZoomOut.setOnAction(e -> canvas.zoomOut());
        btnCenter .setOnAction(e -> canvas.centerView());

        HBox zoomRow = new HBox(4, btnZoomIn, btnZoomOut, btnCenter);
        return new VBox(6, toggleEdit, zoomRow);
    }

    // ── Sección Patrones ──────────────────────────────────────────────────────

    private VBox buildPatternsRow() {
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(PatternLibrary.getPatternNames());
        combo.setValue("Glider");
        combo.setMaxWidth(Double.MAX_VALUE);

        Button btnLoad = wideBtn("📥 Cargar patrón");
        btnLoad.setOnAction(e -> {
            String sel = combo.getValue();
            if (sel != null) controller.loadPattern(sel);
        });

        return new VBox(6, combo, btnLoad);
    }

    // ── Sección Configuración ─────────────────────────────────────────────────

    private VBox buildConfigRow() {
        // Modo toroidal
        ToggleButton toggleTorus = new ToggleButton("🌐 Bordes toroidales");
        toggleTorus.getStyleClass().add("toggle-btn");
        toggleTorus.selectedProperty().bindBidirectional(controller.toroidalProperty());
        toggleTorus.setSelected(true);

        // Selector de tema de color
        Label lblTheme = new Label("Paleta de color:");
        ComboBox<String> comboTheme = new ComboBox<>();
        comboTheme.getItems().addAll(
            "PLASMA", "CLASSIC", "OCEAN", "FIRE", "NEON", "MONO"
        );
        comboTheme.setValue("PLASMA");
        comboTheme.setMaxWidth(Double.MAX_VALUE);
        comboTheme.setOnAction(e -> {
            String val = comboTheme.getValue();
            if (val != null)
                colorScheme.setTheme(CellColorScheme.Theme.valueOf(val));
        });

        return new VBox(6, toggleTorus, lblTheme, comboTheme);
    }

    // ── Sección Demo / Guardar ────────────────────────────────────────────────

    private VBox buildDemoSaveRow() {
        ToggleButton toggleDemo = new ToggleButton("🎬 Modo Demo");
        toggleDemo.getStyleClass().add("toggle-btn");
        toggleDemo.setOnAction(e -> {
            if (toggleDemo.isSelected()) controller.startDemo();
            else                         controller.stopDemo();
        });

        Button btnSave = wideBtn("💾 Guardar estado");
        Button btnLoad = wideBtn("📂 Cargar estado");

        btnSave.setOnAction(e -> saveState());
        btnLoad.setOnAction(e -> loadState());

        return new VBox(6, toggleDemo, btnSave, btnLoad);
    }

    // ── Estadísticas ──────────────────────────────────────────────────────────

    private VBox buildStatsPane() {
        lblGeneration.getStyleClass().add("stat-value");
        lblLiveCells .getStyleClass().add("stat-value");
        lblStability .getStyleClass().add("stat-value");
        lblOffset    .getStyleClass().add("stat-value");
        lblFps       .getStyleClass().add("stat-hint");

        return new VBox(4,
            statRow("Generación:",   lblGeneration),
            statRow("Células vivas:", lblLiveCells),
            statRow("Estabilidad:",  lblStability),
            statRow("Offset:",       lblOffset)
        );
    }

    private HBox statRow(String label, Label value) {
        Label lbl = new Label(label);
        lbl.getStyleClass().add("stat-label");
        HBox row = new HBox(6, lbl, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ── Actualización de stats (llamado cada frame) ───────────────────────────

    public void updateStats() {
        GameGrid grid = controller.getGrid();
        lblGeneration.setText(String.valueOf(grid.getGeneration()));
        lblLiveCells .setText(String.valueOf(grid.getLiveCells()));
        lblStability .setText(formatStability(grid.getStability()));
        lblOffset    .setText(String.format("(%d, %d)", grid.getOffsetX(), grid.getOffsetY()));
    }

    private String formatStability(GameGrid.Stability s) {
        return switch (s) {
            case STABLE       -> "🔵 Estable";
            case OSCILLATING  -> "🟡 Oscilando";
            case RUNNING      -> "🟢 Activo";
            default           -> "⚪ Desconocido";
        };
    }

    // ── Guardar / Cargar ──────────────────────────────────────────────────────

    private void saveState() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Guardar estado");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Conway State", "*.cgol")
        );
        fc.setInitialFileName("estado.cgol");

        Stage stage = (Stage) getScene().getWindow();
        File file   = fc.showSaveDialog(stage);
        if (file == null) return;

        try {
            controller.saveState(file);
        } catch (IOException ex) {
            showAlert("Error al guardar: " + ex.getMessage());
        }
    }

    private void loadState() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Cargar estado");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Conway State", "*.cgol")
        );

        Stage stage = (Stage) getScene().getWindow();
        File file   = fc.showOpenDialog(stage);
        if (file == null) return;

        try {
            controller.loadState(file);
        } catch (IOException ex) {
            showAlert("Error al cargar: " + ex.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    private Separator sep() {
        Separator s = new Separator();
        s.setOpacity(0.3);
        return s;
    }

    private Button iconBtn(String text, String tooltip) {
        Button b = new Button(text);
        b.getStyleClass().add("icon-btn");
        b.setTooltip(new Tooltip(tooltip));
        b.setPrefWidth(44);
        return b;
    }

    private Button wideBtn(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("wide-btn");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
}
