package com.example.cincuentazo.controller;

import com.example.cincuentazo.model.GameState;
import com.example.cincuentazo.service.navigation.Navigable;
import com.example.cincuentazo.service.navigation.Navigator;

/**
 * Controller for the game scene. Turns player actions into calls to
 * {@link GameState} and repaints the cells from the answers the model gives.
 * It holds no Sudoku rules of its own.
 */
public class GameController implements Navigable {
    private Navigator navigator;

    @Override
    public void setNavigator(Navigator navigator) {
        this.navigator = navigator;
    }
}
