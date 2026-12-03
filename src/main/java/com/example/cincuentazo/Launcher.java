package com.example.cincuentazo;

import javafx.application.Application;

/**
 * Plain entry point used when the application is started from a packaged JAR.
 * It delegates to {@link Main} so the JavaFX runtime can launch the
 * application even when the main class does not extend
 * {@link javafx.application.Application}.
 */
public class Launcher {

    /**
     * Prevents instantiation: the class only provides the main method.
     */
    private Launcher() {
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
