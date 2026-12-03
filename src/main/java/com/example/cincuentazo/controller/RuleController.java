package com.example.cincuentazo.controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;

import javafx.event.ActionEvent;

/**
 * Controller for the rules window. Its only action closes the modal once the
 * player has read the rules.
 */
public class RuleController {

    /**
     * Closes the rules window.
     *
     * @param event action event produced by the close button
     */
    @FXML
    private void onCloseRules(ActionEvent event){
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
