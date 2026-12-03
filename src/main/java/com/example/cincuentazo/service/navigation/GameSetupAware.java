package com.example.cincuentazo.service.navigation;

/**
 * A controller that configures a new game after its FXML has been loaded.
 *
 * <p>The navigator uses this contract instead of depending on a concrete
 * controller, so navigation stays decoupled from the game package.</p>
 */
public interface GameSetupAware {

    /**
     * Applies the number of machine players chosen by the human player.
     *
     * @param botsNum number of machine players (1 to 3)
     */
    void setBotCount(int botsNum);
}
