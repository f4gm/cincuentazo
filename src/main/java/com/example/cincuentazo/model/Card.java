package com.example.cincuentazo.model;

import java.util.List;
import java.util.Objects;

/**
 * An immutable playing card, defined by its rank and suit.
 *
 * @param rank the rank of the card (2 to ace)
 * @param suit the suit of the card
 */
public record Card(Rank rank, Suit suit) {

    /**
     * Validates that both components are present.
     */
    public Card {
        Objects.requireNonNull(rank, "rank must not be null");
        Objects.requireNonNull(suit, "suit must not be null");
    }

    /**
     * Returns the values this card may add to the table sum.
     *
     * @return the possible values of the card's rank
     */
    public List<Integer> possibleValues() {
        return rank.possibleValues();
    }
}
