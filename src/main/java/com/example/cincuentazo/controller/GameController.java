package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.GameState;
import com.example.cincuentazo.service.DeckImageService;
import com.example.cincuentazo.service.navigation.GameSetupAware;
import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Random;
import javafx.application.Platform;

public class GameController implements Navigable, GameSetupAware {

    private static final String ACTIVE_TURN_CLASS = "active-turn";

    @FXML private VBox vboxBot1;
    @FXML private VBox vboxBot2;
    @FXML private VBox vboxBot3;

    @FXML private Label labelBot1;
    @FXML private Label labelBot2;
    @FXML private Label labelBot3;

    @FXML private HBox hboxCardsBot1;
    @FXML private HBox hboxCardsBot2;
    @FXML private HBox hboxCardsBot3;

    @FXML private Label sumLabel;
    @FXML private Label turnStateLabel;
    @FXML private Label title;
    @FXML private ImageView deckImage;
    @FXML private ImageView currentCardImage;
    @FXML private Button buttonRules;

    @FXML private VBox vboxPlayer;
    @FXML private HBox hboxPlayerHand;
    @FXML private ImageView card1Image;
    @FXML private ImageView card2Image;
    @FXML private ImageView card3Image;
    @FXML private ImageView card4Image;

    @FXML private VBox asDecision;
    @FXML private Button buttonAsOne;
    @FXML private Button buttonAsTen;

    @FXML private VBox endGame;
    @FXML private Label winnerLabel;
    @FXML private Button restartButton;

    private ImageView[] playerCardsViews;

    private int pendingAceIndex = -1;

    private final DeckImageService deckImageService = new DeckImageService();
    private Navigator navigator;
    private GameState gameState;

    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        playerCardsViews = new ImageView[]{card1Image, card2Image, card3Image, card4Image};

        if (asDecision != null) asDecision.setVisible(false);
        if (endGame != null) endGame.setVisible(false);

        Image reverso = deckImageService.getBackCardImage();
        if (deckImage != null) {
            deckImage.setImage(reverso);
        }
        assignReversoContainer(hboxCardsBot1, reverso);
        assignReversoContainer(hboxCardsBot2, reverso);
        assignReversoContainer(hboxCardsBot3, reverso);

        // The navigator configures the real bot count after loading the FXML.
        // This default keeps the scene usable when it is loaded on its own.
        startNewGame(GameState.MAX_BOTS);
    }

    /**
     * Creates a new match with the chosen number of machine players and renders
     * its initial state.
     *
     * @param botsNum number of machine players (1 to 3)
     */
    private void startNewGame(int botsNum) {
        resetPlayerContainers();
        pendingAceIndex = -1;
        if (asDecision != null) asDecision.setVisible(false);
        if (endGame != null) endGame.setVisible(false);

        gameState = new GameState(botsNum);

        updatePlayerHand(gameState.getPlayerHand());
        updateCartaMesa(gameState.getTableTopCard());
        updateSum(gameState.getCurrentSum());
        turnStateLabel.setText("Tu turno: selecciona una carta para jugar.");
        setActiveTurn(GameState.HUMAN);
    }

    /**
     * Restores every player container to its initial visual state. Used when a
     * new match starts on the same scene.
     */
    private void resetPlayerContainers() {
        for (int i = 0; i <= GameState.MAX_BOTS; i++) {
            VBox container = playerContainer(i);

            if (container != null) {
                container.getStyleClass().remove(ACTIVE_TURN_CLASS);
                container.setOpacity(1);
                container.setDisable(false);
            }
        }
    }


    private  void assignReversoContainer(HBox container, Image reverso) {
        if (container == null || reverso == null) return;
        for (Node nodo : container.getChildren()) {
            if (nodo instanceof ImageView imageView) {
                imageView.setImage(reverso);
            }
        }
    }

    @Override
    public void setBotCount(int botsNum) {
        showBotContainer(vboxBot1, botsNum >= 1);
        showBotContainer(vboxBot2, botsNum >= 2);
        showBotContainer(vboxBot3, botsNum >= 3);

        if (gameState == null || gameState.getBotCount() != botsNum) {
            startNewGame(botsNum);
        }
    }

    public void showBotContainer(VBox container, boolean active) {
        if(container != null) {
            container.setVisible(active);
            container.setManaged(active);
        }
    }

    public void updateSum(int actualSum) {
        sumLabel.setText("Suma en mesa: " + actualSum + " / 50");
    }

    public void updateCartaMesa(Card cardIdentifier) {
        currentCardImage.setImage(deckImageService.getCardImage(cardIdentifier));
    }

    public void updatePlayerHand(List<Card> cardsHand) {
        for (int i = 0; i < playerCardsViews.length; i++) {
            if (i < cardsHand.size() && cardsHand.get(i) != null) {
                playerCardsViews[i].setVisible(true);
                playerCardsViews[i].setManaged(true);
                playerCardsViews[i].setImage(deckImageService.getCardImage(cardsHand.get(i)));
            } else {
                playerCardsViews[i].setVisible(false);
                playerCardsViews[i].setManaged(false);
            }
        }
    }

    public void markEliminatedPlayer(int playerIndex) {
        VBox objetive = playerContainer(playerIndex);

        if (objetive != null) {
            objetive.getStyleClass().remove(ACTIVE_TURN_CLASS);
            objetive.setOpacity(0.4);
            objetive.setDisable(true);
        }
    }

    /**
     * Highlights the container of the player whose turn it is. Index 0 is the
     * human player and indexes 1 to 3 are the machine players.
     *
     * @param playerIndex index of the player that starts its turn
     */
    private void setActiveTurn(int playerIndex) {
        clearActiveTurn();

        VBox target = playerContainer(playerIndex);

        if (target != null && !target.getStyleClass().contains(ACTIVE_TURN_CLASS)) {
            target.getStyleClass().add(ACTIVE_TURN_CLASS);
        }
    }

    /**
     * Removes the turn highlight from every player container.
     */
    private void clearActiveTurn() {
        for (int i = 0; i <= 3; i++) {
            VBox container = playerContainer(i);

            if (container != null) {
                container.getStyleClass().remove(ACTIVE_TURN_CLASS);
            }
        }
    }

    /**
     * Returns the container that holds a player's hand.
     *
     * @param playerIndex 0 for the human player, 1 to 3 for the machine players
     * @return the matching container, or {@code null} for an unknown index
     */
    private VBox playerContainer(int playerIndex) {
        return switch (playerIndex) {
            case 0 -> vboxPlayer;
            case 1 -> vboxBot1;
            case 2 -> vboxBot2;
            case 3 -> vboxBot3;
            default -> null;
        };
    }

    public void showModalAs(boolean visible) {
        if (asDecision != null) {
            asDecision.setVisible(visible);
        }
    }

    public void showGameOver(String winnerGame) {
        clearActiveTurn();

        boolean humanWon = gameState != null && gameState.isHumanActive();
        String winnerMessage = humanWon
                ? "¡Felicidades, " + winnerGame + "! Ganaste la partida."
                : "Ganador: " + winnerGame;

        if (endGame != null) {
            endGame.setStyle("-fx-background-color: rgba(0, 0, 0, 0.72);");
            endGame.setAlignment(javafx.geometry.Pos.CENTER);

            endGame.getChildren().clear();
            endGame.getChildren().add(gameOverPanel(winnerMessage));

            endGame.toFront();
            endGame.setVisible(true);
            return;
        }

        if (turnStateLabel != null && turnStateLabel.getScene() != null
                && turnStateLabel.getScene().getRoot() instanceof javafx.scene.layout.StackPane rootPane) {
            VBox overlay = new VBox();
            overlay.setAlignment(javafx.geometry.Pos.CENTER);
            overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.72);");
            overlay.getChildren().add(gameOverPanel(winnerMessage));
            rootPane.getChildren().add(overlay);
        }
    }

    private VBox gameOverPanel(String winnerMessage) {
        VBox tarjeta = new VBox(18);
        tarjeta.setAlignment(javafx.geometry.Pos.CENTER);
        tarjeta.setMaxWidth(400);
        tarjeta.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        tarjeta.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 16; " +
                "-fx-border-color: #f5c542; -fx-border-width: 2; -fx-border-radius: 16; -fx-padding: 30;");

        Label titulo = new Label("¡PARTIDA FINALIZADA!");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1b1b1b;");

        Label labelGanador = new Label(winnerMessage);
        labelGanador.setStyle("-fx-font-size: 17px; -fx-text-fill: #1e6b38; -fx-font-weight: bold;");
        labelGanador.setWrapText(true);

        Button buttonRestart = new Button("Volver al Inicio");
        buttonRestart.setStyle("-fx-background-color: #1e6b38; -fx-text-fill: #ffffff; " +
                "-fx-font-size: 15px; -fx-font-weight: bold; -fx-padding: 10 24; " +
                "-fx-background-radius: 10; -fx-cursor: hand;");
        buttonRestart.setOnAction(this::onMenu);

        tarjeta.getChildren().addAll(titulo, labelGanador, buttonRestart);
        return tarjeta;
    }

    @FXML
    public void onSelectCard(MouseEvent event) {
        if (gameState == null || !gameState.canHumanPlay()) {
            return;
        }

        ImageView selectCard = (ImageView) event.getSource();
        int selectIndex = -1;

        for (int i = 0; i < playerCardsViews.length; i++) {
            if (playerCardsViews[i] == selectCard) {
                selectIndex = i;
                break;
            }
        }

        List<Card> hand = gameState.getPlayerHand();
        if (selectIndex == -1 || selectIndex >= hand.size() || hand.get(selectIndex) == null) {
            return;
        }

        Card chooseCard = hand.get(selectIndex);
        List<Integer> possibleValues = chooseCard.possibleValues();

        boolean isPlayable = possibleValues.stream().anyMatch(gameState::canAddToSum);
        if (!isPlayable) {
            turnStateLabel.setText("Esa carta excede 50. Elige otra carta de tu mano.");
            return;
        }

        if (possibleValues.size() > 1) {
            pendingAceIndex = selectIndex;
            if (buttonAsTen != null) {
                buttonAsTen.setDisable(!gameState.canAddToSum(10));
            }
            showModalAs(true);
            return;
        }

        executePlayerMove(selectIndex, possibleValues.get(0));
    }

    /**
     * Applies a card played by the human player and updates the view.
     *
     * @param selectIndex position of the card in the hand
     * @param sumValue    value added to the table sum
     */
    private void executePlayerMove(int selectIndex, int sumValue) {
        Card playedCard;

        try {
            playedCard = gameState.playHumanCard(selectIndex, sumValue);
        } catch (IllegalStateException | IllegalArgumentException e) {
            turnStateLabel.setText("No se pudo jugar esa carta: " + e.getMessage());
            return;
        }

        updateSum(gameState.getCurrentSum());
        updateCartaMesa(playedCard);
        updatePlayerHand(gameState.getPlayerHand());
        turnStateLabel.setText("¡Bien! Ahora haz clic en el mazo para robar una carta.");
    }

    @FXML
    private void onPickCard(MouseEvent event) {
        if (gameState == null) {
            return;
        }
        if (!gameState.mustHumanDraw()) {
            turnStateLabel.setText("Primero debes jugar una carta válida de tu mano.");
            return;
        }

        gameState.drawForHuman();
        updatePlayerHand(gameState.getPlayerHand());
        initializeBotsTurn();
    }

    @FXML
    private void onAsUno(ActionEvent event) {
        showModalAs(false);
        if (pendingAceIndex != -1) {
            int idx = pendingAceIndex;
            pendingAceIndex = -1;
            executePlayerMove(idx, 1);
        }
    }

    @FXML
    private void onAsDiez(ActionEvent event) {
        showModalAs(false);
        if (pendingAceIndex != -1) {
            int idx = pendingAceIndex;
            pendingAceIndex = -1;
            executePlayerMove(idx, 10);
        }
    }

    @FXML
    private void onRules(ActionEvent event) {
        navigator.showRules();
    }

    @FXML
    private void onMenu(ActionEvent event) {
        navigator.showWelcome();
    }

    /**
     * Runs the machine players' turns on a background thread. Every change to
     * the view is scheduled on the JavaFX application thread.
     */
    private void initializeBotsTurn() {
        Thread botThread = new Thread(() -> {
            Random random = new Random();

            for (int b = 0; b < gameState.getBotCount(); b++) {
                if (!gameState.isBotActive(b)) {
                    continue;
                }

                final int botIndex = b;
                final String botName = "Bot " + (b + 1);

                Platform.runLater(() -> {
                    setActiveTurn(botIndex + 1);
                    turnStateLabel.setText("Turno de " + botName + " pensando...");
                });

                if (!sleep(1500 + random.nextInt(1001))) {
                    return;
                }

                GameState.BotPlay play = gameState.playBotCard(botIndex);

                if (play == null) {
                    gameState.eliminatePlayer(botIndex + 1);

                    Platform.runLater(() -> {
                        markEliminatedPlayer(botIndex + 1);
                        turnStateLabel.setText(botName + " no tiene jugadas válidas y fue eliminado.");
                    });

                    if (gameState.isGameOver()) {
                        Platform.runLater(this::showGameOverForCurrentState);
                        return;
                    }
                    continue;
                }

                final Card playedCard = play.card();
                final int sumAfterPlay = gameState.getCurrentSum();

                Platform.runLater(() -> {
                    updateCartaMesa(playedCard);
                    updateSum(sumAfterPlay);
                    turnStateLabel.setText(botName + " jugó una carta. Robando del mazo...");
                });

                if (!sleep(1000 + random.nextInt(501))) {
                    return;
                }

                gameState.drawForBot(botIndex);
            }

            Platform.runLater(this::preparePlayerTurn);
        });

        botThread.setDaemon(true);
        botThread.start();
    }

    /**
     * Pauses the background bot thread.
     *
     * @param millis time to wait in milliseconds
     * @return {@code false} when the thread was interrupted
     */
    private boolean sleep(int millis) {
        try {
            Thread.sleep(millis);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Gives the turn back to the human player or eliminates it when no card in
     * its hand can be played.
     */
    private void preparePlayerTurn() {
        if (gameState == null) {
            return;
        }
        if (gameState.isGameOver()) {
            showGameOverForCurrentState();
            return;
        }

        if (!gameState.humanHasValidMove()) {
            gameState.eliminatePlayer(GameState.HUMAN);
            updatePlayerHand(gameState.getPlayerHand());
            markEliminatedPlayer(GameState.HUMAN);
            turnStateLabel.setText("No tienes jugadas válidas. Has sido eliminado.");

            if (gameState.isGameOver()) {
                showGameOverForCurrentState();
            } else {
                initializeBotsTurn();
            }
        } else {
            gameState.beginHumanTurn();
            setActiveTurn(GameState.HUMAN);
            turnStateLabel.setText("Tu turno: selecciona una carta.");
        }
    }

    /**
     * Shows the game-over panel with the name of the only player left.
     */
    private void showGameOverForCurrentState() {
        int winner = gameState.getWinnerIndex();

        String winnerName = switch (winner) {
            case GameState.HUMAN -> "Jugador";
            case 1 -> "Bot 1";
            case 2 -> "Bot 2";
            case 3 -> "Bot 3";
            default -> "Nadie";
        };

        showGameOver(winnerName);
    }

    @FXML
    private void onNewGame(ActionEvent event) {}
}