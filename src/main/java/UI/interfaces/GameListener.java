package UI.interfaces;

import domain.world.GameState;

public interface GameListener {

    void onRepaint(GameState state);
}