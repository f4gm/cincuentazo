package com.example.cincuentazo.model;

import com.example.cincuentazo.model.exception.InvalidMoveException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Holds the rules and the mutable state of a Cincuentazo match: the deck, the
 * hands, the table pile, the table sum and which players are still in play.
 *
 * <p>This class has no JavaFX dependencies. The controller is responsible for
 * rendering its state and for the timing between turns.</p>
 */
public class GameState {

    /** Table sum that no player may exceed. */
    public static final int MAX_SUM = 50;

    /** Number of cards every player keeps in hand. */
    public static final int HAND_SIZE = 4;

    /** Maximum number of machine players. */
    public static final int MAX_BOTS = 3;

    /** Player index used for the human player. */
    public static final int HUMAN = 0;

    /** Generator used to shuffle and deal the cards. */
    private final Random random;

    /** Human player's hand; a {@code null} slot is a card already played. */
    private final List<Card> playerHand = new ArrayList<>(HAND_SIZE);

    /** Hands of the machine players, indexed from 0. */
    private final List<List<Card>> botHands = new ArrayList<>(MAX_BOTS);

    /** Cards played on the table; the last element is the visible card. */
    private final List<Card> tablePile = new ArrayList<>();

    /** Tells which machine players are still in the match. */
    private final boolean[] activeBot = new boolean[MAX_BOTS];

    /** Number of machine players in this match. */
    private final int botCount;

    /** Draw pile. */
    private Deck deck;

    /** Current table sum. */
    private int currentSum;

    /** Tells whether the human player is still in the match. */
    private boolean activePlayer;

    /** Tells whether the human player may play right now. */
    private boolean humanTurn;

    /** Tells whether the human player owes a card drawn from the deck. */
    private boolean mustDraw;

    /**
     * Creates a match with the given number of machine players and a random
     * generator, then deals the initial hands and the initial table card.
     *
     * @param botCount number of machine players (1 to 3)
     * @throws IllegalArgumentException if {@code botCount} is outside
     *                                  {@code 1..}{@link #MAX_BOTS}
     */
    public GameState(int botCount) {
        this(botCount, new Random());
    }

    /**
     * Creates a match with the given number of machine players.
     *
     * @param botCount number of machine players (1 to 3)
     * @param random   generator used to shuffle and deal, injected so tests can
     *                 make the match repeatable
     * @throws IllegalArgumentException if {@code botCount} is outside
     *                                  {@code 1..}{@link #MAX_BOTS}
     * @throws NullPointerException     if {@code random} is {@code null}
     */
    public GameState(int botCount, Random random) {
        if (botCount < 1 || botCount > MAX_BOTS) {
            throw new IllegalArgumentException(
                    "botCount must be between 1 and " + MAX_BOTS
            );
        }

        this.botCount = botCount;
        this.random = Objects.requireNonNull(random, "random must not be null");

        for (int i = 0; i < MAX_BOTS; i++) {
            botHands.add(new ArrayList<>(HAND_SIZE));
        }

        dealInitialState();
    }

    /**
     * Deals four cards to every player and turns the first table card face up.
     */
    private void dealInitialState() {
        deck = new Deck(random);
        playerHand.clear();
        tablePile.clear();
        for (List<Card> hand : botHands) {
            hand.clear();
        }

        activePlayer = true;
        humanTurn = true;
        mustDraw = false;
        for (int i = 0; i < MAX_BOTS; i++) {
            activeBot[i] = i < botCount;
        }

        for (int i = 0; i < HAND_SIZE; i++) {
            playerHand.add(deck.draw());
        }

        for (int b = 0; b < botCount; b++) {
            for (int i = 0; i < HAND_SIZE; i++) {
                botHands.get(b).add(deck.draw());
            }
        }

        Card initialCard = deck.draw();
        tablePile.add(initialCard);
        currentSum = initialCard.possibleValues().get(0);
    }

    /**
     * Returns the number of machine players in this match.
     *
     * @return the number of machine players (1 to 3)
     */
    public int getBotCount() {
        return botCount;
    }

    /**
     * Returns a snapshot of the human player's hand. Played slots are left as
     * {@code null} until a new card is drawn.
     *
     * @return a copy of the human player's hand
     */
    public List<Card> getPlayerHand() {
        return new ArrayList<>(playerHand);
    }

    /**
     * Returns a snapshot of a machine player's hand.
     *
     * @param botIndex machine player index (0 to {@link #getBotCount()} - 1)
     * @return a copy of that machine player's hand
     * @throws IllegalArgumentException if {@code botIndex} is outside the match
     */
    public List<Card> getBotHand(int botIndex) {
        requireBotIndex(botIndex);
        return new ArrayList<>(botHands.get(botIndex));
    }

    /**
     * Returns the card that is currently face up on the table.
     *
     * @return the top card of the table pile
     */
    public Card getTableTopCard() {
        return tablePile.get(tablePile.size() - 1);
    }

    /**
     * Returns the current table sum.
     *
     * @return the sum of the values played so far
     */
    public int getCurrentSum() {
        return currentSum;
    }

    /**
     * Returns how many cards remain in the deck.
     *
     * @return the number of cards left to draw
     */
    public int getDeckSize() {
        return deck.size();
    }

    /**
     * Tells whether the human player is still in the match.
     *
     * @return {@code true} while the human player has not been eliminated
     */
    public boolean isHumanActive() {
        return activePlayer;
    }

    /**
     * Tells whether a machine player is still in the match.
     *
     * @param botIndex machine player index (0 to {@link #getBotCount()} - 1)
     * @return {@code true} while that machine player has not been eliminated
     * @throws IllegalArgumentException if {@code botIndex} is outside the match
     */
    public boolean isBotActive(int botIndex) {
        requireBotIndex(botIndex);
        return activeBot[botIndex];
    }

    /**
     * Tells whether it is the human player's turn.
     *
     * @return {@code true} while the human player is the active player
     */
    public boolean isHumanTurn() {
        return humanTurn;
    }

    /**
     * Gives the turn back to the human player after the machine players have
     * finished their round.
     */
    public void beginHumanTurn() {
        if (activePlayer) {
            humanTurn = true;
        }
    }

    /**
     * Tells whether the human player may play a card right now. The player
     * must be alive, it must be its turn, and it must not owe a draw from the
     * previous turn.
     *
     * @return {@code true} when the human player can select a card
     */
    public boolean canHumanPlay() {
        return activePlayer && humanTurn && !mustDraw;
    }

    /**
     * Tells whether the human player still owes a card drawn from the deck.
     *
     * @return {@code true} after playing a card and before drawing
     */
    public boolean mustHumanDraw() {
        return mustDraw;
    }

    /**
     * Tells whether a card value keeps the table sum within the limit.
     *
     * @param value value the card would add to the table sum
     * @return {@code true} when the resulting sum is at most {@link #MAX_SUM}
     */
    public boolean canAddToSum(int value) {
        return currentSum + value <= MAX_SUM;
    }

    /**
     * Tells whether a card in the human player's hand has at least one value
     * that can be played without exceeding the limit.
     *
     * @param handIndex position in the human player's hand
     * @return {@code true} when the card can be played
     */
    public boolean isHumanCardPlayable(int handIndex) {
        if (handIndex < 0 || handIndex >= playerHand.size()) {
            return false;
        }

        Card card = playerHand.get(handIndex);
        return card != null && card.possibleValues().stream().anyMatch(this::canAddToSum);
    }

    /**
     * Tells whether the human player has at least one playable card.
     *
     * @return {@code true} when the human player can avoid elimination
     */
    public boolean humanHasValidMove() {
        for (Card card : playerHand) {
            if (card != null && card.possibleValues().stream().anyMatch(this::canAddToSum)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Plays a card from the human player's hand, updating the table sum, the
     * table pile and the hand. The player still owes a draw afterwards.
     *
     * @param handIndex position of the card in the human player's hand
     * @param value     value chosen for the card (the ace allows 1 or 10)
     * @return the card that was played
     * @throws IllegalStateException    when the human player is not active or
     *                                  must draw a card first
     * @throws IllegalArgumentException when the index or value is not valid
     * @throws InvalidMoveException     when the value would exceed {@link #MAX_SUM}
     */
    public Card playHumanCard(int handIndex, int value) throws InvalidMoveException {
        if (!activePlayer) {
            throw new IllegalStateException("The human player is not active");
        }
        if (mustDraw) {
            throw new IllegalStateException("The human player must draw a card first");
        }
        if (handIndex < 0 || handIndex >= playerHand.size()) {
            throw new IllegalArgumentException("handIndex is out of range");
        }

        Card card = playerHand.get(handIndex);
        if (card == null) {
            throw new IllegalArgumentException("There is no card in that hand slot");
        }
        if (!card.possibleValues().contains(value)) {
            throw new IllegalArgumentException("The card cannot add that value");
        }
        if (!canAddToSum(value)) {
            throw new InvalidMoveException("That value exceeds the table limit");
        }

        currentSum += value;
        tablePile.add(card);
        playerHand.set(handIndex, null);
        mustDraw = true;
        return card;
    }

    /**
     * Draws a card from the deck for the human player and fills the empty slot
     * left by the card played in the previous turn.
     *
     * @return the drawn card, or {@code null} when no card can be drawn
     * @throws IllegalStateException when the human player does not owe a draw
     */
    public Card drawForHuman() {
        if (!mustDraw) {
            throw new IllegalStateException("The human player does not owe a draw");
        }

        Card drawn = drawFromDeck();
        if (drawn != null) {
            int slot = firstEmptySlot(playerHand);
            if (slot >= 0) {
                playerHand.set(slot, drawn);
            }
        }
        mustDraw = false;
        humanTurn = false;
        return drawn;
    }

    /**
     * Plays the first valid card of a machine player's hand.
     *
     * @param botIndex machine player index (0 to {@link #getBotCount()} - 1)
     * @return the played card and its value, or {@code null} when the machine
     * player has no valid card and must be eliminated
     * @throws IllegalArgumentException if {@code botIndex} is outside the match
     * @throws IllegalStateException    if the machine player is not active
     */
    public BotPlay playBotCard(int botIndex) {
        requireBotIndex(botIndex);

        if (!activeBot[botIndex]) {
            throw new IllegalStateException("The machine player is not active");
        }

        List<Card> hand = botHands.get(botIndex);
        Card chosen = chooseBotCard(hand);
        if (chosen == null) {
            return null;
        }

        int value = chooseBotValue(chosen);
        currentSum += value;
        hand.remove(chosen);
        tablePile.add(chosen);
        return new BotPlay(chosen, value);
    }

    /**
     * Draws a card from the deck for a machine player.
     *
     * @param botIndex machine player index (0 to {@link #getBotCount()} - 1)
     * @return the drawn card, or {@code null} when no card can be drawn
     * @throws IllegalArgumentException if {@code botIndex} is outside the match
     */
    public Card drawForBot(int botIndex) {
        requireBotIndex(botIndex);

        Card drawn = drawFromDeck();
        if (drawn != null) {
            botHands.get(botIndex).add(drawn);
        }
        return drawn;
    }

    /**
     * Removes a player from the match and sends its cards to the bottom of the
     * deck, where they become available to the remaining players.
     *
     * @param playerIndex {@link #HUMAN} for the human player, or 1 to
     *                    {@link #getBotCount()} for a machine player
     * @throws IllegalArgumentException if {@code playerIndex} is not a player
     *                                  of this match
     */
    public void eliminatePlayer(int playerIndex) {
        if (playerIndex == HUMAN) {
            if (!activePlayer) {
                return;
            }
            activePlayer = false;
            humanTurn = false;
            mustDraw = false;
            deck.addToBottom(remainingCards(playerHand));
            playerHand.clear();
            return;
        }

        int botIndex = playerIndex - 1;
        requireBotIndex(botIndex);

        if (!activeBot[botIndex]) {
            return;
        }
        activeBot[botIndex] = false;
        deck.addToBottom(new ArrayList<>(botHands.get(botIndex)));
        botHands.get(botIndex).clear();
    }

    /**
     * Returns how many players are still in the match.
     *
     * @return the number of active players, including the human player
     */
    public int getAliveCount() {
        int alive = activePlayer ? 1 : 0;
        for (int b = 0; b < botCount; b++) {
            if (activeBot[b]) {
                alive++;
            }
        }
        return alive;
    }

    /**
     * Tells whether the match has a winner.
     *
     * @return {@code true} when only one player is still in the match
     */
    public boolean isGameOver() {
        return getAliveCount() <= 1;
    }

    /**
     * Returns the index of the only player still in the match. The human
     * player is {@link #HUMAN}; machine players are 1 to
     * {@link #getBotCount()}.
     *
     * @return the winner's index, or -1 when the match is not over
     */
    public int getWinnerIndex() {
        if (getAliveCount() != 1) {
            return -1;
        }
        if (activePlayer) {
            return HUMAN;
        }
        for (int b = 0; b < botCount; b++) {
            if (activeBot[b]) {
                return b + 1;
            }
        }
        return -1;
    }

    /**
     * Draws a card, recycling the table pile into the deck when it is empty.
     * The last card played on the table always stays face up.
     *
     * @return the drawn card, or {@code null} when no card is available
     */
    private Card drawFromDeck() {
        if (deck.isEmpty() && tablePile.size() > 1) {
            Card topCard = tablePile.remove(tablePile.size() - 1);
            deck.refillAndShuffle(new ArrayList<>(tablePile), true);
            tablePile.clear();
            tablePile.add(topCard);
        }

        return deck.isEmpty() ? null : deck.draw();
    }

    /**
     * Chooses the first card in a hand that can be played without exceeding
     * the table limit.
     *
     * @param hand hand to inspect
     * @return the chosen card, or {@code null} when no card is valid
     */
    private Card chooseBotCard(List<Card> hand) {
        for (Card card : hand) {
            if (card.possibleValues().stream().anyMatch(this::canAddToSum)) {
                return card;
            }
        }
        return null;
    }

    /**
     * Chooses the value a machine player uses for a card. The ace uses 10 when
     * possible and 1 otherwise; every other card has a single value.
     *
     * @param card card being played
     * @return the value added to the table sum
     */
    private int chooseBotValue(Card card) {
        List<Integer> values = card.possibleValues();
        if (values.size() > 1) {
            return canAddToSum(10) ? 10 : 1;
        }
        return values.get(0);
    }

    /**
     * Returns the first empty slot of a hand.
     *
     * @param hand hand to inspect
     * @return the slot index, or -1 when the hand is full
     */
    private int firstEmptySlot(List<Card> hand) {
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i) == null) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Copies the non-null cards of a hand.
     *
     * @param hand hand to copy
     * @return a new list without empty slots
     */
    private List<Card> remainingCards(List<Card> hand) {
        List<Card> remaining = new ArrayList<>(hand.size());
        for (Card card : hand) {
            if (card != null) {
                remaining.add(card);
            }
        }
        return remaining;
    }

    /**
     * Validates a machine player index.
     *
     * @param botIndex index to validate
     * @throws IllegalArgumentException when the index is outside the match
     */
    private void requireBotIndex(int botIndex) {
        if (botIndex < 0 || botIndex >= botCount) {
            throw new IllegalArgumentException("botIndex is out of range: " + botIndex);
        }
    }

    /**
     * Result of a machine player's turn: the card it played and the value that
     * card added to the table sum.
     *
     * @param card  card played by the machine player
     * @param value value added to the table sum
     */
    public record BotPlay(Card card, int value) {
    }
}
