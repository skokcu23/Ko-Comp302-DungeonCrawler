package controller;

import java.util.HashSet;
import java.util.Set;

import javax.swing.Timer;

import UI.interfaces.GameListener;
import UI.managers.ScreenManager;
import config.GameConfig;
import domain.action.ClickResult;
import domain.world.GameState;
import domain.world.Map;
import persistance.PersistenceManager;

public class GameManager {

    private GameListener listener;
    private Timer gameLoop;
    private long lastTime;
    private Set<Integer> pressedKeys;
    private double spawnTimer = 0;
    private PlayManager playManager;
    private boolean isSessionInitialized = false;
    private StatusTickSystem statusTickSystem;
    private ScreenManager screenManager;
    private final HitboxCollisionSystem hitboxSystem = new HitboxCollisionSystem();
    private final LevelEditor levelEditor;

    public GameManager(PlayManager playManager, StatusTickSystem statusTickSystem, ScreenManager screenManager,
            LevelEditor levelEditor) {
        this.playManager = playManager;
        this.statusTickSystem = statusTickSystem;
        this.screenManager = screenManager;
        this.levelEditor = levelEditor;
        this.pressedKeys = new HashSet<>();
    }

    // === UI registration ===

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    // === Game lifecycle ===

    public void startGame() {

        isSessionInitialized = true; // ← Mark session as active
        playManager.startGame("test_map.map.json");
        startLoop();
    }

    public void startGame(Map map) {

        isSessionInitialized = true; // ← Mark session as active
        playManager.startGame(map);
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

        playManager.handleInput(pressedKeys);
        playManager.moveHero(deltaTime);
        playManager.updateEnemies(deltaTime);
        statusTickSystem.update(deltaTime, playManager); // NEW — playManager IS the World

        spawnTimer += deltaTime;
        if (spawnTimer >= GameConfig.ENEMY_SPAWN_INTERVAL_SECONDS) {
            playManager.spawnEnemy();
            spawnTimer = 0;
        }
        hitboxSystem.update(deltaTime, playManager);

        // Check hero death — for now just print and stop the loop.
        // When the game-over UI exists, this will trigger a screen change.
        if (playManager.getHero() != null
                && playManager.getHero().getStats().getHp() <= 0) {
            gameLoop.stop();
            screenManager.showScreen(ScreenManager.ScreenType.GAME_OVER);
            return;
        }

        if (playManager.isGameWon()) {
            gameLoop.stop();
            screenManager.showScreen(ScreenManager.ScreenType.GAME_WON);
            return;
        }

        if (listener != null) {
            GameState state = new GameState(
                    playManager.getCurrentMap(),
                    playManager.getHero(),
                    playManager.getEnemies(),
                    playManager.getClones(),
                    playManager.getHitboxes()); // NEW
            listener.onRepaint(state);
        }
    }

    public void pauseGame() {
        stopLoop();
    }

    public void resumeGame() {
        startLoop();
    }

    public void resetSession() {
        this.isSessionInitialized = false;
        this.stopLoop(); // Make sure the game loop isn't ticking in the background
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
            isSessionInitialized = true; // ← Mark session as active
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

    public ClickResult mouseClicked(int x, int y) {
        return playManager.clickObject(x, y);
    }

    public ClickResult inventoryItemClicked(int index) {
        return playManager.clickInventoryItem(index);
    }

    public PlayManager getPlayManager() {
        return playManager;
    }

    // === Getters ===

    public boolean isSessionInitialized() {
        return isSessionInitialized;
    }

    public LevelEditor getLevelEditor() {
        return levelEditor;
    }

}