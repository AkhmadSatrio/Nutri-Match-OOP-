package com.nutrimatch;

import com.nutrimatch.config.DatabaseConnection;
import com.nutrimatch.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main application entry point for NUTRI-MATCH desktop client.
 * Built purely in Java without FXML, utilizing JavaFX controls and layout primitives.
 * Manages the top-level application lifecycle and guarantees graceful JDBC teardown on exit.
 */
public class MainApp extends Application {

    private SceneManager sceneManager;

    @Override
    public void start(Stage primaryStage) {
        // Initialize central scene & state manager (configures responsive window sizing)
        this.sceneManager = new SceneManager(primaryStage);

        // Display Phase 1: Input Data Diri & Profil Klinis
        this.sceneManager.showInputDataDiri();
    }

    @Override
    public void stop() {
        // Safely release JDBC database connection upon window closure
        try {
            DatabaseConnection.getInstance().closeConnection();
        } catch (Exception ignored) {
            // Teardown during application exit
        }
    }

    /**
     * Standard Java main method.
     *
     * @param args Command-line execution arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
