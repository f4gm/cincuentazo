package com.example.cincuentazo.model;

import com.example.cincuentazo.model.exception.EmptyDeckException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link Deck}: composition, drawing, refill and shuffle
 * behaviour using a repeatable random generator.
 */
class DeckTest {

    @Test
    void newDeckHas52Cards() {
        Deck deck = new Deck(new Random(1));

        assertEquals(52, deck.size());
        assertFalse(deck.isEmpty());
    }

    @Test
    void newDeckHas52DifferentCards() {
        Deck deck = new Deck(new Random(1));
        Set<Card> unique = new HashSet<>();

        while (!deck.isEmpty()) {
            unique.add(deck.draw());
        }

        assertEquals(52, unique.size());
    }

    @Test
    void drawRemovesOneCard() {
        Deck deck = new Deck(new Random(1));

        deck.draw();

        assertEquals(51, deck.size());
    }

    @Test
    void drawingAllCardsEmptiesTheDeck() {
        Deck deck = new Deck(new Random(1));

        for (int i = 0; i < 52; i++) {
            deck.draw();
        }

        assertTrue(deck.isEmpty());
    }

    @Test
    void drawOnEmptyDeckThrows() {
        Deck deck = new Deck(new Random(1));
        drawAll(deck);

        assertThrows(EmptyDeckException.class, deck::draw);
    }

    @Test
    void sameSeedGivesSameOrder() {
        Deck first = new Deck(new Random(42));
        Deck second = new Deck(new Random(42));

        assertEquals(first.draw(), second.draw());
    }

    @Test
    void addToBottomPutsCardsAtTheEndInOrder() {
        Deck deck = new Deck(new Random(1));
        drawAll(deck);
        Card first = new Card(Rank.TWO, Suit.HEARTS);
        Card second = new Card(Rank.THREE, Suit.HEARTS);

        deck.addToBottom(List.of(first, second));

        assertEquals(2, deck.size());
        assertEquals(first, deck.draw());
        assertEquals(second, deck.draw());
    }

    @Test
    void refillAndShuffleRestoresTheDeck() {
        Deck deck = new Deck(new Random(1));
        List<Card> pile = drawAll(deck);

        deck.refillAndShuffle(pile, true);

        assertEquals(52, deck.size());
        assertEquals(new HashSet<>(pile), new HashSet<>(drawAll(deck)));
    }

    private List<Card> drawAll(Deck deck) {
        List<Card> drawn = new ArrayList<>();
        while (!deck.isEmpty()) {
            drawn.add(deck.draw());
        }
        return drawn;
    }
}
