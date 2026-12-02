package com.example.cincuentazo.controller;

import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Welcome scene controller: starts a new game when the player clicks the start
 * button or presses ENTER anywhere in the scene.
 */
public class WelcomeController implements Navigable {

    @FXML
    private ToggleGroup grupoOponentes;

    @FXML
    private ToggleButton button1Bot;

    @FXML
    private ToggleButton button2Bot;

    @FXML
    private ToggleButton button3Bot;

    @FXML
    private Button buttonStart;

    @FXML
    private Button buttonRules;


    private Navigator navigator;

    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    private Button gameButton;

    /**
     * Connects ENTER to the start action once the button belongs to a scene.
     * The button is not focusable, so ENTER is handled only once.
     */
    @FXML
    public void initialize() {
        button1Bot.setUserData(1);
        button2Bot.setUserData(2);
        button3Bot.setUserData(3);

        buttonStart.disableProperty().bind(grupoOponentes.selectedToggleProperty().isNull());
        buttonStart.setFocusTraversable(false);
        buttonStart.sceneProperty().addListener((observable, oldScene, scene) -> {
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
    private void onStart(ActionEvent event) throws IOException {

        confirmAndStart();

        ToggleButton seleccionado = (ToggleButton) grupoOponentes.getSelectedToggle();
        int cantidadBots = (int) seleccionado.getUserData();

    }
    /**
     * Asks for confirmation and, when accepted, navigates to the game scene.
     */
    private void confirmAndStart() {
        boolean confirmed = AlertHelper.showConfirmation(
                "Nuevo Juego",
                "¿Estás seguro de iniciar una nueva partida?"
        );

        if (confirmed) {
            navigator.showGame();
        }
    }

    @FXML
    private void onRules() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cincuentazo/view/Rules.fxml"));
        Parent root = loader.load();

        Stage stageRules = new Stage();
        stageRules.setTitle("Reglas del Juego");
        stageRules.setScene(new Scene(root));
        stageRules.initModality(Modality.APPLICATION_MODAL);
        stageRules.setResizable(false);
        stageRules.showAndWait();
    }
}
