package com.example.cincuentazo.controller;

import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyEvent;

/**
 * Welcome scene controller: starts a new game when the player clicks the start
 * button or presses ENTER anywhere in the scene.
 */
public class WelcomeController implements Navigable {

    /** Toggle group that keeps only one opponent count selected. */
    @FXML
    private ToggleGroup opponentsGroup;

    /** Toggle that selects one machine player. */
    @FXML
    private ToggleButton button1Bot;

    /** Toggle that selects two machine players. */
    @FXML
    private ToggleButton button2Bot;

    /** Toggle that selects three machine players. */
    @FXML
    private ToggleButton button3Bot;

    /** Button that starts the match. */
    @FXML
    private Button startButton;

    /** Navigator used to open the game or the rules window. */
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

    /**
     * Connects ENTER to the start action once the button belongs to a scene.
     * The button is not focusable, so ENTER is handled only once.
     */
    @FXML
    public void initialize() {
        button1Bot.setUserData(1);
        button2Bot.setUserData(2);
        button3Bot.setUserData(3);

        startButton.disableProperty().bind(opponentsGroup.selectedToggleProperty().isNull());
        startButton.setFocusTraversable(false);
        startButton.sceneProperty().addListener((observable, oldScene, scene) -> {
            if (scene != null) {
                scene.addEventHandler(KeyEvent.KEY_PRESSED, new EnterKeyAdapter(this::confirmAndStart));
            }
        });
    }

    /**
     * Handles the start button and navigates to the game scene.
     *
     * @param event the button press that triggered the action
     */
    @FXML
    private void onStart(ActionEvent event) {
        confirmAndStart();
    }

    /**
     * Reads the chosen number of opponents and, after confirmation, navigates
     * to the game scene.
     */
    private void confirmAndStart() {
        if (!(opponentsGroup.getSelectedToggle() instanceof ToggleButton selected)) {
            return;
        }

        int botCount = (int) selected.getUserData();
        boolean confirmed = AlertHelper.showConfirmation(
                "Nuevo Juego",
                "¿Estás seguro de iniciar una nueva partida?"
        );

        if (confirmed) {
            navigator.showGame(botCount);
        }
    }

    /**
     * Opens the rules window.
     */
    @FXML
    private void onRules() {
        navigator.showRules();
    }
}
