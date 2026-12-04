package com.example.cincuentazo.controller;

import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;
import com.example.cincuentazo.service.navigation.SummaryAware;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for the game-over scene: renders the match summary
 * provided by the Navigator and restarts the game.
 */
public class GameOverController implements Navigable, SummaryAware {

    /** Navigator used to return to a new match. */
    private Navigator navigator;

    /**
     * Stores the navigator injected by {@link Navigator} after the FXML has
     * been loaded.
     *
     * @param navigator the shared navigator instance
     */
    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    /** Label that displays the summary passed by the navigator. */
    @FXML
    private Label messageLabel;

    /**
     * Starts a new game and returns to the game scene.
     */
    @FXML
    private void restartGame() {
        navigator.showWelcome();
    }

    /**
     * Shows the message. The Navigator calls this after the FXML is loaded,
     * so {@code messageLabel} has already been injected.
     *
     * @param message text shown on the game-over screen
     */
    @Override
    public void setSummary(String message) {
        messageLabel.setText(message);
    }
}
