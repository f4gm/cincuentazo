package com.example.cincuentazo.model;

import java.util.Arrays;
import java.util.List;

/**
 * The thirteen ranks of a standard deck. Each rank knows the values it can
 * add to the table sum. Ranks with a single value always add that value;
 * the ace has two possible values (1 or 10) and the game picks one.
 */
public enum Rank {
    ACE(1, 10),
    TWO(2),
    THREE(3),
    FOUR(4),
    FIVE(5),
    SIX(6),
    SEVEN(7),
    EIGHT(8),
    NINE(0),
    TEN(10),
    JACK(-10),
    QUEEN(-10),
    KING(-10);

    private final List<Integer> possibleValues;

    /**
     * Creates a rank with the values it may contribute to the table sum.
     *
     * @param values the possible values of this rank
     */
    Rank(int... values) {
        this.possibleValues = Arrays.stream(values).boxed().toList();
    }

    /**
     * Returns the values this rank may contribute to the table sum.
     *
     * @return an unmodifiable list with one value, or two for the ace
     */
    public List<Integer> possibleValues() {
        return possibleValues;
    }
}
