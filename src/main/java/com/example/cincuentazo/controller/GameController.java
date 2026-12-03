package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.Deck;
import com.example.cincuentazo.model.GameState;
import com.example.cincuentazo.service.DeckImageService;
import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.application.Platform;

public class GameController implements Navigable {

    @FXML private VBox vboxBot1;
    @FXML private VBox vboxBot2;
    @FXML private VBox vboxBot3;

    @FXML private Label labelBot1;
    @FXML private Label labelBot2;
    @FXML private Label labelBot3;

    @FXML private HBox hboxCardsBot1;
    @FXML private HBox hboxCardsBot2;
    @FXML private HBox hboxCardsBot3;

    @FXML private Label labelSuma;
    @FXML private Label labelEstadoTurno;
    @FXML private Label titulo;
    @FXML private ImageView imgMazo;
    @FXML private ImageView imgCartaMesa;
    @FXML private Button buttonRules;

    @FXML private VBox vboxPlayer;
    @FXML private HBox hboxManoPlayer;
    @FXML private ImageView imgCarta1;
    @FXML private ImageView imgCarta2;
    @FXML private ImageView imgCarta3;
    @FXML private ImageView imgCarta4;

    @FXML private VBox eleccionAs;
    @FXML private Button buttonAsUno;
    @FXML private Button buttonAsDiez;

    @FXML private VBox finJuego;
    @FXML private Label labelGanador;
    @FXML private Button buttonRestart;

    private ImageView[] playerCardsViews;

    private Deck deck;

    private final List<Card> playerHand = new ArrayList<>(4);

    private final List<Card> tablePile = new ArrayList<>();

    private int currentSum = 0;

    private int pendingAceIndex = -1;

    private boolean canPlayCard = true;

    private boolean mustDrawCard = false;

    private final DeckImageService deckImageService = new DeckImageService();
    private Navigator navigator;

    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        playerCardsViews = new ImageView[]{imgCarta1, imgCarta2, imgCarta3, imgCarta4};

        if (eleccionAs != null) eleccionAs.setVisible(false);
        if (finJuego != null) finJuego.setVisible(false);

        Image reverso = deckImageService.getBackCardImage();
        if (imgMazo != null) {
            imgMazo.setImage(reverso);
        }
        assignReversoContainer(hboxCardsBot1, reverso);
        assignReversoContainer(hboxCardsBot2, reverso);
        assignReversoContainer(hboxCardsBot3, reverso);

        initialDistribution();
    }

    private final List<List<Card>> botHands = List.of(
            new ArrayList<>(4),
            new ArrayList<>(4),
            new ArrayList<>(4)
    );

    private final boolean[] activeBot = {true, true, true};

    private boolean activePlayer = true;

    private void initialDistribution() {
        deck = new Deck(new Random());
        playerHand.clear();
        tablePile.clear();

        for (int i = 0; i < 4; i++) {
            playerHand.add(deck.draw());
        }

        for (int b = 0; b < 3; b++) {
            botHands.get(b).clear();
            activeBot[b] = true;
            for (int i = 0; i < 4; i++) {
                botHands.get(b).add(deck.draw());
            }
        }
        activePlayer = true;
        updatePlayerHand(playerHand);

        Card initialCard = deck.draw();
        tablePile.add(initialCard);
        currentSum = initialCard.possibleValues().get(0);

        updateCartaMesa(initialCard);
        updateSum(currentSum);
        updateStatusTurn("Tu turno: selecciona una carta para jugar.", true);
    }


    private  void assignReversoContainer(HBox container, Image reverso) {
        if (container == null || reverso == null) return;
        for (Node nodo : container.getChildren()) {
            if (nodo instanceof ImageView imageView) {
                imageView.setImage(reverso);
            }
        }
    }

    public void configurarPartida(int botsNum) {
        showBotContainer(vboxBot1, botsNum >= 1);
        showBotContainer(vboxBot2, botsNum >= 2);
        showBotContainer(vboxBot3, botsNum >= 3);
    }

    public void showBotContainer(VBox container, boolean active) {
        if(container != null) {
            container.setVisible(active);
            container.setManaged(active);
        }
    }

    public void updateSum(int actualSum) {
        labelSuma.setText("Suma en mesa: " + actualSum + " / 50");
    }

    public void updateCartaMesa(Card cardIdentifier) {
        imgCartaMesa.setImage(deckImageService.getCardImage(cardIdentifier));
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
        VBox objetive = switch (playerIndex) {
            case 0 -> vboxPlayer;
            case 1 -> vboxBot1;
            case 2 -> vboxBot2;
            case 3 -> vboxBot3;
            default -> null;
        };

        if (objetive != null) {
            objetive.setOpacity(0.4);
            objetive.setDisable(true);
        }
    }

    public void updateStatusTurn(String message, boolean playerTurn) {
        if (labelEstadoTurno != null) {
            labelEstadoTurno.setText(message);
        }
        this.canPlayCard = playerTurn;
        this. mustDrawCard = false;
    }

    public void showModalAs(boolean visible) {
        if (eleccionAs != null) {
            eleccionAs.setVisible(visible);
        }
    }

    public void showGameOver(String winnerGame) {
        String winnerMessage = activePlayer
                ? "¡Felicidades, " + winnerGame + "! Ganaste la partida."
                : "Ganador: " + winnerGame;

        if (finJuego != null) {
            finJuego.setStyle("-fx-background-color: rgba(0, 0, 0, 0.72);");
            finJuego.setAlignment(javafx.geometry.Pos.CENTER);

            finJuego.getChildren().clear();
            finJuego.getChildren().add(gameOverPanel(winnerMessage));

            finJuego.toFront();
            finJuego.setVisible(true);
            return;
        }

        if (labelEstadoTurno != null && labelEstadoTurno.getScene() != null
                && labelEstadoTurno.getScene().getRoot() instanceof javafx.scene.layout.StackPane rootPane) {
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
        if (!canPlayCard || mustDrawCard) {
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

        if (selectIndex == -1 || playerHand.get(selectIndex) == null){
            return;
        }

        Card chooseCard = playerHand.get(selectIndex);
        List<Integer> posibleValue = chooseCard.possibleValues();

        boolean isPlayable = posibleValue.stream().anyMatch(v -> currentSum + v <= 50);
        if (!isPlayable) {
            labelEstadoTurno.setText("Esa carta excede 50. Elige otra carta de tu mano.");
            return;
        }

        if (posibleValue.size() > 1) {
            pendingAceIndex = selectIndex;
            if (buttonAsDiez != null) {
                buttonAsDiez.setDisable((currentSum + 10 > 50));
            }
            showModalAs(true);
            return;
        }

        executePlayerMove(selectIndex, posibleValue.get(0));

    }

    private void executePlayerMove(int selectIndex, int sumValue) {
        Card playedCard = playerHand.get(selectIndex);
        currentSum += sumValue;
        tablePile.add(playedCard);

        updateSum(currentSum);
        updateCartaMesa(playedCard);

        playerHand.set(selectIndex, null);
        updatePlayerHand(playerHand);

        canPlayCard = false;
        mustDrawCard = true;
        labelEstadoTurno.setText("¡Bien! Ahora haz clic en el mazo para robar una carta.");


    }

    @FXML
    private void onPickCard(MouseEvent event) {
        if (!mustDrawCard) {
            labelEstadoTurno.setText("Primero debes jugar una carta válida de tu mano.");
            return;
        }

        if (deck.isEmpty() && tablePile.size() > 1) {
            Card cartaSuperior = tablePile.remove(tablePile.size() - 1);
            deck.refillAndShuffle(new ArrayList<>(tablePile), true);
            tablePile.clear();
            tablePile.add(cartaSuperior);
        }

        if (!deck.isEmpty()) {
            Card newCard = deck.draw();
            for (int i = 0; i < playerHand.size(); i++) {
                if (playerHand.get(i) == null) {
                    playerHand.set(i, newCard);
                    break;
                }
            }
            updatePlayerHand(playerHand);
        }

        mustDrawCard = false;

        mustDrawCard = false;
        initializeBotsTurn();
    }

    private  boolean validPlayerMove(List<Card> hand) {
        for (Card c : hand) {
            if (c != null && c.possibleValues().stream().anyMatch(v -> currentSum + v <= 50)){
            return true;
            }
        }
        return false;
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
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/cincuentazo/view/Rules.fxml")
            );
            Parent root = loader.load();

            Stage stageReglas = new Stage();
            stageReglas.setTitle("Reglas del Juego");
            stageReglas.setScene(new Scene(root));
            stageReglas.initModality(Modality.APPLICATION_MODAL);
            stageReglas.setResizable(false);
            stageReglas.showAndWait();
        } catch (IOException e) {
            System.err.println("Error al abrir la ventana de reglas: " + e.getMessage());
        }
    }

    @FXML
    private void onMenu(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/cincuentazo/view/Welcome.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Cincuentazo");
            stage.show();
        } catch (IOException e) {
            System.err.println("Error al volver a la pantalla de inicio: " + e.getMessage());
        }
    }

    private void initializeBotsTurn() {
        Thread hiloBots = new Thread(() -> {
            Random random = new Random();
            VBox[] botContainer = {vboxBot1, vboxBot2, vboxBot3};

            for (int b = 0; b < 3; b++) {
                if (botContainer[b] == null || !botContainer[b].isVisible() || !activeBot[b]) {
                    continue;
                }

                final int botIndex = b;
                final String botName = "Bot " + (b + 1);

                Platform.runLater(() ->
                        labelEstadoTurno.setText("Turno de " + botName + " pensando...")
                );

                try {
                    Thread.sleep(1500 + random.nextInt(1001));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                List<Card> botHand = botHands.get(botIndex);
                Card playedCard = chooseBotCard(botHand);

                if (playedCard == null) {
                    activeBot[botIndex] = false;
                    deck.addToBottom(new ArrayList<>(botHand));
                    botHand.clear();

                    Platform.runLater(() -> {
                        markEliminatedPlayer(botIndex + 1);
                        labelEstadoTurno.setText(botName + " no tiene jugadas válidas y fue eliminado.");
                    });

                    if (verifyGameOver()) return;
                    continue;
                }

                int totalSum = calculateBotCard(playedCard);
                currentSum += totalSum;
                botHand.remove(playedCard);
                tablePile.add(playedCard);

                Platform.runLater(() -> {
                    updateCartaMesa(playedCard);
                    updateSum(currentSum);
                    labelEstadoTurno.setText(botName + " jugó una carta. Robando del mazo...");
                });

                try {
                    Thread.sleep(1000 + random.nextInt(501));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }

                resetDeck();
                if (!deck.isEmpty()) {
                    botHand.add(deck.draw());
                }
            }

            Platform.runLater(this::preparePlayerTurn);
        });

        hiloBots.setDaemon(true);
        hiloBots.start();
    }

    private Card chooseBotCard(List<Card> hand) {
        for (Card c : hand) {
            if (c.possibleValues().stream().anyMatch(v -> currentSum + v <= 50)) {
                return c;
            }
        }
        return null;
    }

    private int calculateBotCard(Card carta) {
        List<Integer> values = carta.possibleValues();
        if (values.size() > 1) {
            return (currentSum + 10 <= 50) ? 10 : 1;
        }
        return values.get(0);
    }

    private void resetDeck() {
        if (deck.isEmpty() && tablePile.size() > 1) {
            Card topCard = tablePile.remove(tablePile.size() - 1);
            deck.refillAndShuffle(new ArrayList<>(tablePile), true);
            tablePile.clear();
            tablePile.add(topCard);
        }
    }

    private void preparePlayerTurn() {
        if (verifyGameOver()) return;

        if (!validPlayerMove(playerHand)) {
            activePlayer = false;
            List<Card> remainCards = new ArrayList<>();
            for (Card c : playerHand) {
                if (c != null) remainCards.add(c);
            }
            deck.addToBottom(remainCards);
            playerHand.clear();
            updatePlayerHand(playerHand);
            markEliminatedPlayer(0);
            labelEstadoTurno.setText("No tienes jugadas válidas. Has sido eliminado.");

            if (!verifyGameOver()) {
                initializeBotsTurn();
            }
        } else {
            canPlayCard = true;
            labelEstadoTurno.setText("Tu turno: selecciona una carta.");
        }
    }

    private boolean verifyGameOver() {
        int vivos = activePlayer ? 1 : 0;
        String lastStand = "juador";

        VBox[] contenedoresBots = {vboxBot1, vboxBot2, vboxBot3};
        for (int b = 0; b < 3; b++) {
            if (contenedoresBots[b] != null && contenedoresBots[b].isVisible() && activeBot[b]) {
                vivos++;
                lastStand = "Bot " + (b + 1);
            }
        }

        if (vivos <= 1) {
            final String winnerGame = lastStand;
            Platform.runLater(() -> showGameOver(winnerGame));
            return true;
        }
        return false;
    }


    @FXML
    private void onNewGame(ActionEvent event) {}


    public void renderBoard(GameState state) {}
}