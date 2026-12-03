package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.GameState;
import com.example.cincuentazo.service.DeckImageService;
import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class GameController implements Navigable {

    @FXML private Label statusLabel;
    @FXML private Label tableSumLabel;
    @FXML private Label deckCountLabel;

    @FXML private ImageView tableCardView;
    @FXML private ImageView deckView;

    @FXML private HBox tableArea;
    @FXML private StackPane tableStack;
    @FXML private HBox humanHand;
    @FXML private HBox opponentsBox;

    private final DeckImageService deckImageService = new DeckImageService();
    private Navigator navigator;

    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        deckView.setImage(deckImageService.getBackCardImage());
    }

    @FXML
    private void onNewGame(ActionEvent event) {}


    public void renderBoard(GameState state) {}
}