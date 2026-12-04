package com.example.cincuentazo.model.exception;

/**
 * Checked exception thrown when a player tries to play a card that would make
 * the table sum exceed {@code GameState.MAX_SUM}.
 *
 * <p>It is checked on purpose: an invalid move is an expected situation the
 * caller must handle, for example by showing a message and letting the player
 * choose another card.</p>
 */
public class InvalidMoveException extends Exception {

    /**
     * Creates the exception with a description of the rule that was broken.
     *
     * @param message description of the invalid move
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}
