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

    @FXML
    private ToggleGroup opponentsGroup;

    @FXML
    private ToggleButton button1Bot;

    @FXML
    private ToggleButton button2Bot;

    @FXML
    private ToggleButton button3Bot;

    @FXML
    private Button startButton;

    @FXML
    private Button rulesButton;


    private Navigator navigator;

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

    @FXML
    private void onRules() {
        navigator.showRules();
    }
}
