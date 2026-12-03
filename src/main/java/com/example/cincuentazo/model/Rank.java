package com.example.cincuentazo.model;

import java.util.Arrays;
import java.util.List;

/**
 * The thirteen ranks of a standard deck. Each rank knows the values it can
 * add to the table sum. Ranks with a single value always add that value;
 * the ace has two possible values (1 or 10) and the game picks one.
 */
public enum Rank {
    /** Ace: adds 1 or 10, whichever the player chooses. */
    ACE(1, 10),
    /** Two: adds 2. */
    TWO(2),
    /** Three: adds 3. */
    THREE(3),
    /** Four: adds 4. */
    FOUR(4),
    /** Five: adds 5. */
    FIVE(5),
    /** Six: adds 6. */
    SIX(6),
    /** Seven: adds 7. */
    SEVEN(7),
    /** Eight: adds 8. */
    EIGHT(8),
    /** Nine: adds nothing. */
    NINE(0),
    /** Ten: adds 10. */
    TEN(10),
    /** Jack: subtracts 10. */
    JACK(-10),
    /** Queen: subtracts 10. */
    QUEEN(-10),
    /** King: subtracts 10. */
    KING(-10);

    /** Values this rank may contribute to the table sum. */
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
