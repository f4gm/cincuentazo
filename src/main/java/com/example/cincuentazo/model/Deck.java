package com.example.cincuentazo.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.example.cincuentazo.model.exception.EmptyDeckException;

/**
 * The draw pile. The top card is the first element of the internal list.
 * The random generator is injected so shuffling can be made repeatable in tests.
 */
public class Deck {

    /** Cards remaining in the deck. Index 0 is the top card. */
    private final List<Card> cards = new ArrayList<>();

    /** Random generator used by every shuffle. */
    private final Random random;

    /**
     * Creates a full 52-card deck and shuffles it.
     *
     * @param random the generator used for every shuffle
     */
    public Deck(Random random) {
        this.random = random;
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        shuffle();
    }

    /**
     * Removes and returns the top card.
     *
     * @return the card taken from the top of the deck
     * @throws EmptyDeckException if the deck is empty
     */
    public Card draw() {
        if (isEmpty()) {
            throw new EmptyDeckException("The deck is empty");
        }
        return cards.remove(0);
    }

    /**
     * Places cards at the bottom of the deck, keeping their order.
     * Used when an eliminated player's hand goes back to the deck.
     *
     * @param newCards the cards to add at the bottom
     */
    public void addToBottom(List<Card> newCards) {
        cards.addAll(newCards);
    }

    /**
     * Adds cards to the deck and shuffles the whole deck. Used when the
     * deck runs out and the table pile is recycled.
     *
     * @param pile the cards to add before shuffling
     * @param shuffle indicate whether or not the deck is shuffled
     */
    public void refillAndShuffle(List<Card> pile, boolean shuffle) {
        cards.addAll(pile);
        if (shuffle) {
            this.shuffle();
        }
    }

    /**
     * Tells whether the deck has no cards left.
     *
     * @return true if there are no cards to draw
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Returns how many cards remain in the deck.
     *
     * @return the number of cards in the deck
     */
    public int size() {
        return cards.size();
    }

    /**
     * Shuffles the cards using the injected random generator.
     */
    private void shuffle() {
        Collections.shuffle(cards, random);
    }
}
