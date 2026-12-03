package com.example.cincuentazo;

import java.io.IOException;

import com.example.cincuentazo.service.navigation.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX game entry point: creates the Navigator and displays the
 * welcome scene on the main stage.
 */
public class Main extends Application {

    /**
     * Creates the application entry point.
     */
    public Main() {
    }

    /**
     * Creates the navigator and displays the welcome scene on the primary
     * stage.
     *
     * @param stage primary stage provided by the JavaFX runtime
     * @throws IOException if the welcome scene cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        Navigator navigator = new Navigator(stage);
        navigator.showWelcome();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }
}