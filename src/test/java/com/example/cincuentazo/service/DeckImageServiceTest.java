package com.example.cincuentazo.service;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import com.example.cincuentazo.model.Card;
import com.example.cincuentazo.model.Rank;
import com.example.cincuentazo.model.Suit;
import javafx.scene.image.Image;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link DeckImageService}: file-name mapping, bundled resources and
 * JavaFX image loading.
 */
@DisplayName("DeckImageService")
class DeckImageServiceTest {

    private static final String CARD_IMAGE_PATH = "/com/example/cincuentazo/playing-cards";

    private final DeckImageService service = new DeckImageService();

    @BeforeAll
    static void startJavaFxToolkit() throws InterruptedException {
        CountDownLatch toolkitReady = new CountDownLatch(1);

        try {
            Platform.startup(toolkitReady::countDown);
        } catch (IllegalStateException alreadyStarted) {
            // Toolkit ya estaba inicializado.
            toolkitReady.countDown();
        }

        if (!toolkitReady.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("JavaFX toolkit no se inicializó a tiempo");
        }
    }

    // ---------- Nombres / rutas (puros) ----------

    @Test
    @DisplayName("getCardImageName devuelve <suit>_<rank>.png")
    void getCardImageNameReturnsSuitRankAndPng() {
        assertAll(
                () -> assertEquals("clubs_A.png",
                        service.getCardImageName(new Card(Rank.ACE, Suit.CLUBS))),
                () -> assertEquals("hearts_10.png",
                        service.getCardImageName(new Card(Rank.TEN, Suit.HEARTS))),
                () -> assertEquals("spades_K.png",
                        service.getCardImageName(new Card(Rank.KING, Suit.SPADES))),
                () -> assertEquals("diamonds_9.png",
                        service.getCardImageName(new Card(Rank.NINE, Suit.DIAMONDS)))
        );
    }

    @Test
    @DisplayName("cada carta válida apunta a un .png existente")
    void everyCardMapsToExistingPngResource() {
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                Card card = new Card(rank, suit);

                String fileName = service.getCardImageName(card);
                assertTrue(fileName.endsWith(".png"), () -> "Sin .png: " + fileName);

                String resource = CARD_IMAGE_PATH + "/" + fileName;
                assertNotNull(DeckImageService.class.getResource(resource),
                        () -> "Falta recurso: " + resource);
            }
        }
    }

    @Test
    @DisplayName("getCardImagePath devuelve ruta classpath completa")
    void getCardImagePathReturnsClasspathResourcePath() {
        Card card = new Card(Rank.ACE, Suit.CLUBS);

        assertEquals(CARD_IMAGE_PATH + "/clubs_A.png", service.getCardImagePath(card));
    }

    @Test
    @DisplayName("getBackCardImagePath devuelve back_light.png")
    void getBackCardImagePathReturnsBackLightPng() {
        assertEquals(CARD_IMAGE_PATH + "/back_light.png", service.getBackCardImagePath());
    }

    @Test
    @DisplayName("card null produce NullPointerException")
    void nullCardThrowsNullPointerException() {
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> service.getCardImageName(null)),
                () -> assertThrows(NullPointerException.class, () -> service.getCardImagePath(null)),
                () -> assertThrows(NullPointerException.class, () -> service.getCardImage(null))
        );
    }

    // ---------- Carga de imagen JavaFX ----------

    @Test
    @DisplayName("getCardImage carga el PNG de una carta sin error")
    void getCardImageLoadsBundledPng() {
        Card card = new Card(Rank.ACE, Suit.CLUBS);

        Image image = service.getCardImage(card);

        assertNotNull(image);
        assertFalse(image.isError(), () -> "No se pudo cargar: " + image.getException());
        assertTrue(image.getUrl().endsWith("/clubs_A.png"), image::getUrl);
    }

    @Test
    @DisplayName("getBackCardImage carga back_light.png sin error")
    void getBackCardImageLoadsBundledPng() {
        Image image = service.getBackCardImage();

        assertNotNull(image);
        assertFalse(image.isError(), () -> "No se pudo cargar: " + image.getException());
        assertTrue(image.getUrl().endsWith("/back_light.png"), image::getUrl);
    }

    @Test
    @DisplayName("getCardImage lanza IllegalStateException si falta el recurso")
    void getCardImageThrowsIllegalStateExceptionWhenResourceMissing() {
        DeckImageService broken = new DeckImageService() {
            @Override
            public String getCardImageName(Card card) {
                return "no_existe.png";
            }
        };
        Card card = new Card(Rank.ACE, Suit.CLUBS);

        assertThrows(IllegalStateException.class, () -> broken.getCardImage(card));
    }
}