package com.example.cincuentazo.model;

import com.example.cincuentazo.model.exception.InvalidMoveException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link GameState}: dealing, turn phases, playing, drawing,
 * elimination and end-of-game detection without loading JavaFX.
 */
class GameStateTest {

    @Test
    void newGameDealsFourCardsToEveryPlayer() {
        GameState state = new GameState(3, new Random(1));

        assertEquals(GameState.HAND_SIZE, state.getPlayerHand().size());
        assertFalse(state.getPlayerHand().contains(null));

        for (int b = 0; b < 3; b++) {
            assertEquals(GameState.HAND_SIZE, state.getBotHand(b).size());
            assertFalse(state.getBotHand(b).contains(null));
        }
    }

    @Test
    void newGameStartsWithTheTableCardValue() {
        GameState state = new GameState(2, new Random(7));

        Card tableCard = state.getTableTopCard();

        assertEquals(tableCard.possibleValues().get(0), state.getCurrentSum());
        assertEquals(2, state.getBotCount());
        assertEquals(
                GameState.HAND_SIZE * (1 + state.getBotCount()) + 1,
                52 - state.getDeckSize()
        );
    }

    @Test
    void onlyTheChosenNumberOfBotsIsActive() {
        GameState state = new GameState(1, new Random(1));

        assertTrue(state.isBotActive(0));
        assertThrows(IllegalArgumentException.class, () -> state.isBotActive(1));
    }

    @Test
    void playingAndDrawingUpdatesHandSumAndDeck() throws InvalidMoveException {
        GameState state = new GameState(1, new Random(3));
        int handIndex = firstPlayableIndex(state);
        int value = firstPlayableValue(state, handIndex);
        int previousSum = state.getCurrentSum();
        int previousDeckSize = state.getDeckSize();

        Card played = state.playHumanCard(handIndex, value);

        assertEquals(previousSum + value, state.getCurrentSum());
        assertEquals(played, state.getTableTopCard());
        assertNull(state.getPlayerHand().get(handIndex));
        assertTrue(state.mustHumanDraw());
        assertFalse(state.canHumanPlay());
        assertEquals(previousDeckSize, state.getDeckSize());

        Card drawn = state.drawForHuman();

        assertNotNull(drawn);
        assertFalse(state.getPlayerHand().contains(null));
        assertFalse(state.mustHumanDraw());
        assertFalse(state.isHumanTurn());
        assertFalse(state.canHumanPlay());
        assertEquals(previousDeckSize - 1, state.getDeckSize());

        state.beginHumanTurn();

        assertTrue(state.isHumanTurn());
        assertTrue(state.canHumanPlay());
    }

    @Test
    void eliminatingTheHumanPlayerSendsItsCardsToTheDeck() {
        GameState state = new GameState(1, new Random(5));
        int handSize = state.getPlayerHand().size();
        int previousDeckSize = state.getDeckSize();

        state.eliminatePlayer(GameState.HUMAN);

        assertFalse(state.isHumanActive());
        assertTrue(state.getPlayerHand().isEmpty());
        assertEquals(previousDeckSize + handSize, state.getDeckSize());
    }

    @Test
    void eliminatingTheLastRivalEndsTheGame() {
        GameState state = new GameState(1, new Random(9));

        state.eliminatePlayer(1);

        assertTrue(state.isGameOver());
        assertEquals(GameState.HUMAN, state.getWinnerIndex());
        assertEquals(1, state.getAliveCount());
    }

    @Test
    void botPlayConsumesOneCardAndUpdatesTheSum() {
        GameState state = new GameState(1, new Random(11));
        int previousSum = state.getCurrentSum();

        GameState.BotPlay play = state.playBotCard(0);

        assertNotNull(play);
        assertEquals(previousSum + play.value(), state.getCurrentSum());
        assertEquals(play.card(), state.getTableTopCard());
        assertEquals(GameState.HAND_SIZE - 1, state.getBotHand(0).size());
    }

    @Test
    void botCountMustBeBetweenOneAndThree() {
        assertThrows(IllegalArgumentException.class, () -> new GameState(0));
        assertThrows(IllegalArgumentException.class, () -> new GameState(4));
    }

    private int firstPlayableIndex(GameState state) {
        List<Card> hand = state.getPlayerHand();
        for (int i = 0; i < hand.size(); i++) {
            if (state.isHumanCardPlayable(i)) {
                return i;
            }
        }
        throw new IllegalStateException("The initial hand has no playable card");
    }

    private int firstPlayableValue(GameState state, int handIndex) {
        for (int value : state.getPlayerHand().get(handIndex).possibleValues()) {
            if (state.canAddToSum(value)) {
                return value;
            }
        }
        throw new IllegalStateException("The selected card has no playable value");
    }
}
