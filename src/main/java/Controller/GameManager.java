package Controller;

import Domain.Action;
import Interfaces.GameListener;
import Interfaces.GameState;
import Technical.GameConfig;
import Technical.PersistenceManager;

import javax.swing.Timer;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class GameManager {

    private static GameManager instance;
    private GameListener listener;
    private Timer gameLoop;
    private long lastTime;
    private Set<Integer> pressedKeys;
    private double spawnTimer = 0;
    private double ShadowCloneSpawnTimer = 0;
    private boolean isLoadedGame = false;

    private PlayManager playManager = PlayManager.getInstance();

    // Private constructor for singleton class.
    private GameManager() {
        this.pressedKeys = new HashSet<>();
    }

    public static GameManager getInstance() {
        if (instance == null)
            instance = new GameManager();
        return instance;
    }

    // === UI registration ===

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    // === Game lifecycle ===

    public void startGame() {
        isLoadedGame = false; // ← mark as new game
        playManager.startGame("maps/test_map.json");
        startLoop();
    }

    public boolean isLoadedGame() {
        return isLoadedGame;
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

        playManager.handleInput(pressedKeys);
        playManager.moveHero(deltaTime);
        playManager.updateEnemies(deltaTime);
        ShadowCloneSpawnTimer += deltaTime;
        if (ShadowCloneSpawnTimer >= GameConfig.SHADOW_CLONE_SPAWN_INTERVAL_SECONDS) {
            playManager.spawnShadowClone();
            ShadowCloneSpawnTimer = 0;
        }
        spawnTimer += deltaTime;
        if (spawnTimer >= GameConfig.ENEMY_SPAWN_INTERVAL_SECONDS) {
            playManager.spawnEnemy();
            spawnTimer = 0;
        }

        if (listener != null) {
            GameState state = new GameState(
                    playManager.getCurrentMap(),
                    playManager.getHero(),
                    playManager.getEnemies(),
                    playManager.getActiveShadowClone());
            listener.onRepaint(state);
        }
    }

    public void pauseGame() {
        stopLoop();
    }

    public void resumeGame() {
        startLoop();
    }

    public void saveGame(String saveName) {
        playManager.getPersistenceManager().saveGame(
                playManager.getCurrentMap(),
                playManager.getHero(),
                saveName);
    }

    public void loadGame(String filePath) {
        stopLoop();
        PersistenceManager.SaveData data = playManager.getPersistenceManager().loadGame(filePath);
        if (data != null) {
            playManager.loadGame(data.map(), data.hero());
            isLoadedGame = true; // ← mark as loaded
            startLoop();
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

    public PlayManager getPlayManager() {
        return playManager;
    }
}