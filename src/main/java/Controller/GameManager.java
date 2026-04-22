package Controller;

import Interfaces.GameListener;
import Interfaces.GameState;
import Technical.GameConfig;
import Domain.Action;

import javax.swing.Timer;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class GameManager {

    private PlayManager playManager;
    private GameListener listener;
    private Timer gameLoop;
    private long lastTime;
    private Set<Integer> pressedKeys;

    public GameManager() {
        this.playManager = new PlayManager();
        this.pressedKeys = new HashSet<>();
    }

    // === UI registration ===

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    // === Game lifecycle ===

    public void startGame() {
        playManager.startGame("test_map.json");
        startLoop();
    }

    // === Game loop ===

    private void startLoop() {
        lastTime = System.nanoTime();
        gameLoop = new Timer(GameConfig.FRAME_DELAY_MS, e -> tick());
        gameLoop.start();
    }

    private void stopLoop() {
        if (gameLoop != null && gameLoop.isRunning()) {
            gameLoop.stop();
        }
    }

    private void tick() {
        long now = System.nanoTime();
        double deltaTime = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        // 1. Input → velocity
        playManager.handleInput(pressedKeys);

        // 2. Update game state
        playManager.moveHero(deltaTime);

        // 3. Build snapshot and notify UI
        if (listener != null) {
            GameState state = new GameState(
                    playManager.getCurrentMap(),
                    playManager.getHero());
            listener.onRepaint(state);
        }
    }

    // === Input forwarding (called by UI) ===

    public void keyPressed(int keyCode) {
        pressedKeys.add(keyCode);
    }

    public void keyReleased(int keyCode) {
        pressedKeys.remove(keyCode);
    }

    public List<Action> mouseClicked(int x, int y) {
        return playManager.clickObject(x, y);
    }

    public List<Action> inventoryItemClicked(int index) {
        return playManager.clickInventoryItem(index);
    }
}