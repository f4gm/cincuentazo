package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.GameState;
import com.example.cincuentazo.model.exception.InvalidMoveException;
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

/**
 * Controller for the game scene. It translates human clicks and machine turns
 * into calls on {@link GameState}, then renders the resulting state in the
 * FXML view.
 *
 * <p>The machine players act on a daemon thread, so every view update is
 * scheduled on the JavaFX application thread with {@link Platform#runLater}.</p>
 */
public class GameController implements Navigable, GameSetupAware {

    /** CSS class applied to the container of the player whose turn it is. */
    private static final String ACTIVE_TURN_CLASS = "active-turn";

    /** Container of the first machine player. */
    @FXML private VBox vboxBot1;

    /** Container of the second machine player. */
    @FXML private VBox vboxBot2;

    /** Container of the third machine player. */
    @FXML private VBox vboxBot3;

    /** Face-down hand of the first machine player. */
    @FXML private HBox hboxCardsBot1;

    /** Face-down hand of the second machine player. */
    @FXML private HBox hboxCardsBot2;

    /** Face-down hand of the third machine player. */
    @FXML private HBox hboxCardsBot3;

    /** Label with the current table sum. */
    @FXML private Label sumLabel;

    /** Label with the current turn instruction. */
    @FXML private Label turnStateLabel;

    /** Face-down deck image the human player clicks to draw. */
    @FXML private ImageView deckImage;

    /** Image of the card currently face up on the table. */
    @FXML private ImageView currentCardImage;

    /** Container of the human player. */
    @FXML private VBox vboxPlayer;

    /** First card of the human player's hand. */
    @FXML private ImageView card1Image;

    /** Second card of the human player's hand. */
    @FXML private ImageView card2Image;

    /** Third card of the human player's hand. */
    @FXML private ImageView card3Image;

    /** Fourth card of the human player's hand. */
    @FXML private ImageView card4Image;

    /** Dialog that asks whether the ace adds 1 or 10. */
    @FXML private VBox asDecision;

    /** Button that plays the selected ace as 10. */
    @FXML private Button buttonAsTen;

    /** Image views that make up the human player's hand. */
    private ImageView[] playerCardsViews;

    /** Hand position of the ace waiting for its value, or -1 when none. */
    private int pendingAceIndex = -1;

    /** Service that resolves and loads the card images. */
    private final DeckImageService deckImageService = new DeckImageService();

    /** Navigator used to open the rules and game-over scenes. */
    private Navigator navigator;

    /** Model that owns the rules and the state of the current match. */
    private GameState gameState;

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
     * Initializes the card views, hides the ace dialog and starts a default
     * match. The navigator applies the real number of machine players later
     * through {@link #setBotCount(int)}.
     */
    @FXML
    public void initialize() {
        playerCardsViews = new ImageView[]{card1Image, card2Image, card3Image, card4Image};

        if (asDecision != null) asDecision.setVisible(false);

        Image backCardImage = deckImageService.getBackCardImage();
        if (deckImage != null) {
            deckImage.setImage(backCardImage);
        }
        assignBackContainer(hboxCardsBot1, backCardImage);
        assignBackContainer(hboxCardsBot2, backCardImage);
        assignBackContainer(hboxCardsBot3, backCardImage);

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

        gameState = new GameState(botsNum);

        updatePlayerHand(gameState.getPlayerHand());
        updateTableCard(gameState.getTableTopCard());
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

    /**
     * Replaces the image of every card view inside a container with the
     * card-back image.
     *
     * @param container container whose card views are updated
     * @param reverso   card-back image to apply
     */
    private void assignBackContainer(HBox container, Image reverso) {
        if (container == null || reverso == null) return;
        for (Node nodo : container.getChildren()) {
            if (nodo instanceof ImageView imageView) {
                imageView.setImage(reverso);
            }
        }
    }

    /**
     * Shows or hides the containers of the machine players and starts a new
     * match when the requested count differs from the current one.
     *
     * @param botsNum number of machine players (1 to 3)
     */
    @Override
    public void setBotCount(int botsNum) {
        showBotContainer(vboxBot1, botsNum >= 1);
        showBotContainer(vboxBot2, botsNum >= 2);
        showBotContainer(vboxBot3, botsNum >= 3);

        if (gameState == null || gameState.getBotCount() != botsNum) {
            startNewGame(botsNum);
        }
    }

    /**
     * Shows or hides a machine player container and keeps it out of the layout
     * when hidden.
     *
     * @param container container to update; ignored when {@code null}
     * @param active    {@code true} to show the player, {@code false} to hide it
     */
    public void showBotContainer(VBox container, boolean active) {
        if(container != null) {
            container.setVisible(active);
            container.setManaged(active);
        }
    }

    /**
     * Updates the label that shows the current table sum.
     *
     * @param actualSum sum currently on the table
     */
    public void updateSum(int actualSum) {
        sumLabel.setText("Suma en mesa: " + actualSum + " / 50");
    }

    /**
     * Shows the given card face up on the table.
     *
     * @param cardIdentifier card to display
     */
    public void updateTableCard(Card cardIdentifier) {
        currentCardImage.setImage(deckImageService.getCardImage(cardIdentifier));
    }

    /**
     * Renders the human player's hand. Empty slots are hidden and unmanaged so
     * the remaining cards stay aligned.
     *
     * @param cardsHand cards to show, in hand order
     */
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

    /**
     * Marks a player as eliminated by dimming and disabling its container.
     *
     * @param playerIndex 0 for the human player, 1 to 3 for the machine players
     */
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

    /**
     * Shows or hides the dialog used to choose the value of an ace.
     *
     * @param visible {@code true} to show the dialog, {@code false} to hide it
     */
    public void showModalAs(boolean visible) {
        if (asDecision != null) {
            asDecision.setVisible(visible);
        }
    }

    /**
     * Handles a click on one of the human player's cards. Rejects cards that
     * would exceed the table limit and asks for the ace value when needed.
     *
     * @param event click event produced by the selected card view
     */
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
        } catch (InvalidMoveException e) {
            turnStateLabel.setText("Esa carta excede 50. Elige otra carta de tu mano.");
            return;
        } catch (IllegalStateException | IllegalArgumentException e) {
            turnStateLabel.setText("No se pudo jugar esa carta: " + e.getMessage());
            return;
        }

        updateSum(gameState.getCurrentSum());
        updateTableCard(playedCard);
        updatePlayerHand(gameState.getPlayerHand());
        turnStateLabel.setText("¡Bien! Ahora haz clic en el mazo para robar una carta.");
    }

    /**
     * Draws a card for the human player after a valid play and then starts the
     * machine players' round.
     *
     * @param event click event produced by the deck image
     */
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

    /**
     * Plays the pending ace as 1 and closes the value dialog.
     *
     * @param event action event produced by the "+1" button
     */
    @FXML
    private void onAsOne(ActionEvent event) {
        showModalAs(false);
        if (pendingAceIndex != -1) {
            int idx = pendingAceIndex;
            pendingAceIndex = -1;
            executePlayerMove(idx, 1);
        }
    }

    /**
     * Plays the pending ace as 10 and closes the value dialog.
     *
     * @param event action event produced by the "+10" button
     */
    @FXML
    private void onAsTen(ActionEvent event) {
        showModalAs(false);
        if (pendingAceIndex != -1) {
            int idx = pendingAceIndex;
            pendingAceIndex = -1;
            executePlayerMove(idx, 10);
        }
    }

    /**
     * Opens the rules window.
     *
     * @param event action event produced by the rules button
     */
    @FXML
    private void onRules(ActionEvent event) {
        navigator.showRules();
    }

    /**
     * Opens the welcome window.
     *
     * @param event action event produced by the return button
     */
    @FXML
    private void onReturnMenu(ActionEvent event) {
        navigator.showWelcome();
    }

    /**
     * Runs the machine players' turns on a background thread. Every change to
     * the view is scheduled on the JavaFX application thread.
     */
    private void initializeBotsTurn() {
        Thread botThread = new Thread(() -> {
            try {
                runBotsTurn();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        botThread.setDaemon(true);
        botThread.start();
    }

    /**
     * Plays the turns of every active machine player, pausing between the
     * play and the draw. The pauses can be interrupted, so the method declares
     * {@link InterruptedException} and the caller decides how to stop the thread.
     *
     * @throws InterruptedException if the bot thread is interrupted while paused
     */
    private void runBotsTurn() throws InterruptedException {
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

            Thread.sleep(2000 + random.nextInt(2001));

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
                updateTableCard(playedCard);
                updateSum(sumAfterPlay);
                turnStateLabel.setText(botName + " jugó una carta. Robando del mazo...");
            });

            Thread.sleep(2000 + random.nextInt(2001));

            gameState.drawForBot(botIndex);
        }

        Platform.runLater(this::preparePlayerTurn);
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
     * Builds the final message and navigates to the game-over scene.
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

        String message = winner == GameState.HUMAN
                ? "¡Felicidades, " + winnerName + "! Ganaste la partida."
                : "Ganador: " + winnerName;

        clearActiveTurn();
        navigator.showGameOver(message);
    }
}