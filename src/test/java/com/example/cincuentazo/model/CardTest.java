package com.example.cincuentazo.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link Card}: rank values, equality and null validation.
 */
class CardTest {

    @Test
    void numberCardAddsItsOwnValue() {
        assertEquals(List.of(7), new Card(Rank.SEVEN, Suit.HEARTS).possibleValues());
    }

    @Test
    void nineAddsNothing() {
        assertEquals(List.of(0), new Card(Rank.NINE, Suit.SPADES).possibleValues());
    }

    @Test
    void faceCardsSubtractTen() {
        assertEquals(List.of(-10), new Card(Rank.JACK, Suit.CLUBS).possibleValues());
        assertEquals(List.of(-10), new Card(Rank.QUEEN, Suit.DIAMONDS).possibleValues());
        assertEquals(List.of(-10), new Card(Rank.KING, Suit.HEARTS).possibleValues());
    }

    @Test
    void aceCanAddOneOrTen() {
        assertEquals(List.of(1, 10), new Card(Rank.ACE, Suit.SPADES).possibleValues());
    }

    @Test
    void cardsWithSameRankAndSuitAreEqual() {
        assertEquals(new Card(Rank.TEN, Suit.CLUBS), new Card(Rank.TEN, Suit.CLUBS));
    }

    @Test
    void cardsWithDifferentSuitAreNotEqual() {
        assertNotEquals(new Card(Rank.TEN, Suit.CLUBS), new Card(Rank.TEN, Suit.SPADES));
    }

    @Test
    void nullRankIsRejected() {
        assertThrows(NullPointerException.class, () -> new Card(null, Suit.CLUBS));
    }

    @Test
    void nullSuitIsRejected() {
        assertThrows(NullPointerException.class, () -> new Card(Rank.ACE, null));
    }
}
