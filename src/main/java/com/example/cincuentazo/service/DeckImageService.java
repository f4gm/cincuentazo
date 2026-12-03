package com.example.cincuentazo.service;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.Rank;
import com.example.cincuentazo.model.Suit;
import javafx.scene.image.Image;

/**
 * Resolves image file names and loads bundled card images.
 *
 * <p>Maps a card's {@link Suit} and {@link Rank} to the file-name convention
 * used by the bundled {@code playing-cards} image set (for example
 * {@code clubs_A}, {@code hearts_10} or {@code spades_K}). The name/path
 * methods only build strings; {@link #getCardImage(Card)} and
 * {@link #getBackCardImage()} load a JavaFX {@link Image}. Rendering
 * (e.g. an {@code ImageView}) is the view's responsibility.</p>
 */
public class DeckImageService {

    /**
     * Base classpath directory that contains the card image files.
     */
    private static final String CARD_IMAGE_PATH = "/com/example/cincuentazo/playing-cards";

    /**
     * Creates a new {@code DeckImageService}.
     */
    public DeckImageService() {}

    /**
     * Returns the file-name token for a rank, matching the bundled image set.
     *
     * @param rank the rank to convert; {@code null} maps to an empty string
     * @return the image token ({@code "A"}, {@code "2"}..{@code "10"},
     *         {@code "J"}, {@code "Q"}, {@code "K"}), or an empty string if
     *         the rank is {@code null} or unknown
     */
    private String getRankName(Rank rank) {
        switch (rank) {
            case ACE -> {
                return "A";
            }
            case TWO -> {
                return "2";
            }
            case THREE -> {
                return "3";
            }
            case FOUR -> {
                return "4";
            }
            case FIVE -> {
                return "5";
            }
            case SIX -> {
                return "6";
            }
            case SEVEN -> {
                return "7";
            }
            case EIGHT -> {
                return "8";
            }
            case NINE -> {
                return "9";
            }
            case TEN -> {
                return "10";
            }
            case JACK -> {
                return "J";
            }
            case QUEEN -> {
                return "Q";
            }
            case KING -> {
                return "K";
            }
            case null, default -> {
                return "";
            }
        }
    }

    /**
     * Returns the file-name token for a suit, matching the bundled image set.
     *
     * @param suit the suit to convert; {@code null} maps to an empty string
     * @return {@code "clubs"}, {@code "hearts"}, {@code "spades"} or
     *         {@code "diamonds"}, or an empty string if the suit is
     *         {@code null} or unknown
     */
    private String getSuitName(Suit suit) {
        switch (suit) {
            case CLUBS -> {
                return "clubs";
            }
            case HEARTS -> {
                return "hearts";
            }
            case SPADES -> {
                return "spades";
            }
            case DIAMONDS -> {
                return "diamonds";
            }
            case null, default -> {
                return "";
            }
        }
    }

    /**
     * Builds the image file name for a card.
     *
     * @param card the card to resolve; must not be {@code null}
     * @return the file name in {@code <suit>_<rank>.png} form, for example
     *         {@code clubs_A.png} or {@code hearts_10.png}
     * @throws NullPointerException if {@code card} is {@code null}
     */
    public String getCardImageName(Card card) {
        Rank rank = card.rank();
        Suit suit = card.suit();

        return getSuitName(suit) + "_" + getRankName(rank) + ".png";
    }

    /**
     * Builds the classpath resource path for a card image.
     *
     * @param card the card to resolve; must not be {@code null}
     * @return {@code CARD_IMAGE_PATH + '/' + } the image file name
     *         (including the {@code .png} extension)
     * @throws NullPointerException if {@code card} is {@code null}
     * @see #getCardImageName(Card)
     */
    public String getCardImagePath(Card card) {
        String name = getCardImageName(card);
        return CARD_IMAGE_PATH + "/" + name;
    }

    /**
     * Builds the classpath resource path of the card-back image used for face-down cards.
     *
     * <p>Uses the bundled {@code back_light.png} asset in {@code CARD_IMAGE_PATH};
     * no {@link Card} is required because the back is the same for every card.</p>
     *
     * @return {@code CARD_IMAGE_PATH + "/back_light.png"}
     * @see #getCardImagePath(Card)
     */
    public String getBackCardImagePath() {
        return CARD_IMAGE_PATH + "/" + "back_light.png";
    }

    /**
     * Loads a face-up image for the given card.
     *
     * @param card the card to render; must not be {@code null}
     * @return a decoded {@link Image}; check {@link Image#isError()}
     * @throws NullPointerException if {@code card} is {@code null}
     * @throws IllegalStateException if no matching image resource exists
     * @see #getCardImagePath(Card)
     */
    public Image getCardImage(Card card) {
        String resource = CARD_IMAGE_PATH + "/" + getCardImageName(card);
        var url = getClass().getResource(resource);
        if (url == null) {
            throw new IllegalStateException("Image not found: " + resource);
        }
        return new Image(url.toExternalForm());
    }

    /**
     * Loads the face-down card-back image.
     *
     * @return a decoded {@link Image} of {@code back_light.png};
     *         check {@link Image#isError()}
     * @throws IllegalStateException if the {@code back_light.png} resource is missing
     * @see #getBackCardImagePath()
     */
    public Image getBackCardImage() {
        String resource = CARD_IMAGE_PATH + "/back_light.png";
        var url = getClass().getResource(resource);
        if (url == null) {
            throw new IllegalStateException("Image not found: " + resource);
        }
        return new Image(url.toExternalForm());
    }
}
