package com.example.cincuentazo.model.exception;

/**
 * Unchecked exception thrown when a card is requested from an empty deck.
 *
 * <p>It is unchecked because it signals a broken precondition: the game must
 * check whether the deck is empty before drawing, so callers are not forced to
 * declare or catch it.</p>
 */
public class EmptyDeckException extends RuntimeException {

    /**
     * Creates the exception with a description of the failed draw.
     *
     * @param message description of the failed draw
     */
    public EmptyDeckException(String message) {
        super(message);
    }
}
