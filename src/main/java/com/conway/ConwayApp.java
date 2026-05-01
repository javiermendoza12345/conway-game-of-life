package com.conway;

import com.conway.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Conway's Game of Life — Entry Point
 *
 * Arquitectura MVC limpia:
 *   Model   → GameGrid, Cell, CellState
 *   View    → MainView, GridCanvas, ControlPanel
 *   Control → GameController, InputHandler
 */
public class ConwayApp extends Application {

    public static final String APP_TITLE  = "Conway's Game of Life";
    public static final int    WIN_WIDTH  = 1280;
    public static final int    WIN_HEIGHT = 650;

    @Override
    public void start(Stage stage) {
        MainView root = new MainView();

        Scene scene = new Scene(root, WIN_WIDTH, WIN_HEIGHT);
        scene.getStylesheets().add(
            getClass().getResource("/styles.css").toExternalForm()
        );

        stage.setTitle(APP_TITLE);
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        // Inicia el loop de animación después de que el stage esté visible
        root.startRenderLoop();
    }

    @Override
    public void stop() {
        // Limpieza al cerrar (detiene AnimationTimer)
        // El MainView se encarga internamente
    }

    public static void main(String[] args) {
        launch(args);
    }
}
