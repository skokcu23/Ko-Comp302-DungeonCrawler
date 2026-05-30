package controller;

import java.util.Collections;
import java.util.List;

import config.GameConfig;
import domain.gameobjects.GameObject;
import domain.world.Map;
import factory.GameObjectFactory;
import persistance.PersistenceManager;

/**
 * Controller for the level-design screen. Holds the in-progress Map
 * and exposes the operations the DesignScreen's UI invokes:
 * place, remove, clear, random-fill, save, load.
 *
 * Knows nothing about play mode — no hero, no enemies, no combat. To
 * transition into play mode, the DesignScreen reads the in-progress
 * Map via getCurrentMap() and hands it to PlayManager.
 *
 * Dependencies are injected so the same factory and persistence
 * instances are shared with the rest of the app.
 */
public class LevelEditor {

    private final GameObjectFactory gameObjectFactory;
    private final PersistenceManager persistenceManager;
    private Map currentMap;

    /** Probability a randomly-placed chest is locked. Configurable. */
    private static final double CHEST_LOCK_CHANCE = 0.8; // was 0.4
    private static final int CHESTS_PER_RANDOM_FILL = 3;

    public LevelEditor(GameObjectFactory gameObjectFactory,
            PersistenceManager persistenceManager) {
        this.gameObjectFactory = gameObjectFactory;
        this.persistenceManager = persistenceManager;
    }

    /** Starts a fresh empty map. Called when entering design mode. */
    public void startDesign() {
        currentMap = new Map();
    }

    /** Replaces the in-progress map with a loaded one. */
    public void setCurrentMap(Map map) {
        this.currentMap = map;
    }

    public Map getCurrentMap() {
        return currentMap;
    }

    /**
     * Places an object of the given type at the tile under the click.
     * No-op if the tile is out of bounds or already occupied (the UI
     * should ensure the click is on a valid empty tile before calling,
     * but we guard here defensively).
     */
    public void placeObject(String type, int mouseX, int mouseY) {
        if (currentMap == null)
            return;

        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        if (!currentMap.isWithinBounds(tileX, tileY))
            return;
        if (currentMap.getObject(tileX, tileY) != null)
            return;

        GameObject obj = gameObjectFactory.createObject(type);
        obj.setTileX(tileX);
        obj.setTileY(tileY);
        currentMap.addObject(obj);
    }

    /** Removes the object at the clicked tile, if any. */
    public void removeObject(int mouseX, int mouseY) {
        if (currentMap == null)
            return;

        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        if (!currentMap.isWithinBounds(tileX, tileY))
            return;
        currentMap.removeObject(tileX, tileY);
    }

    /** Removes every object from the map. */
    public void clearMap() {
        if (currentMap == null)
            return;

        for (int x = 0; x < currentMap.getWidth(); x++) {
            for (int y = 0; y < currentMap.getHeight(); y++) {
                if (currentMap.getObject(x, y) != null) {
                    currentMap.removeObject(x, y);
                }
            }
        }
    }

    /**
     * Random fill per spec: place itemCount random items on empty tiles.
     * Chests among them get filled with random loot using the 8+/10 roll
     * mechanic. About 40% of chests are locked and get a matching key
     * placed elsewhere on the map.
     *
     * If there's no room on the map for a locked chest's key, the chest is
     * left unlocked so it remains openable.
     */
    public void randomlyPlaceItems(int itemCount) {
        if (currentMap == null)
            return;

        java.util.Random random = new java.util.Random();
        List<int[]> emptyTiles = currentMap.getEmptyTiles();
        Collections.shuffle(emptyTiles);

        // 1. Place itemCount regular items.
        List<GameObject> items = gameObjectFactory.createRandomItem(itemCount);
        for (GameObject item : items) {
            if (emptyTiles.isEmpty())
                return;
            int[] tile = emptyTiles.remove(0);
            item.setTileX(tile[0]);
            item.setTileY(tile[1]);
            currentMap.addObject(item);
        }

        // 2. Place a small number of chests, filled per the 8+/10 mechanic.
        // Some chests get locked + matching key placed on the map.
        int chestCount = CHESTS_PER_RANDOM_FILL;
        for (int i = 0; i < chestCount; i++) {
            if (emptyTiles.isEmpty())
                break;
            domain.gameobjects.Chest chest = (domain.gameobjects.Chest) gameObjectFactory.createObject("chest");
            int[] tile = emptyTiles.remove(0);
            chest.setTileX(tile[0]);
            chest.setTileY(tile[1]);
            currentMap.addObject(chest);

            gameObjectFactory.fillChestRandomly(chest);

            // Maybe lock the chest. We need an empty tile for the key; if
            // we can't place one, leave the chest unlocked so it's openable.
            boolean shouldLock = random.nextDouble() < CHEST_LOCK_CHANCE;
            if (shouldLock && !emptyTiles.isEmpty()) {
                domain.gameobjects.Key key = gameObjectFactory.lockChestWithKey(chest);
                int[] keyTile = emptyTiles.remove(0);
                key.setTileX(keyTile[0]);
                key.setTileY(keyTile[1]);
                currentMap.addObject(key);
                System.out.println("LOCKED chest at (" + chest.getTileX() + "," + chest.getTileY()
                        + ") lockId=" + chest.getLockId() + " key at (" + keyTile[0] + "," + keyTile[1] + ")");
            }
        }
    }

    /**
     * Save under a user-given name. Throws if the name is null/empty.
     * Uses the existing PersistenceManager.saveMap (which handles JSON
     * serialization) until Pass 2 introduces the dedicated map-design
     * persistence path.
     */
    public void saveAs(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Save name cannot be empty");
        }
        if (currentMap == null) {
            throw new IllegalStateException("No map to save");
        }
        persistenceManager.saveMap(currentMap, name);
    }

    /**
     * Backwards-compat save using a default name. The DesignScreen should
     * call saveAs with a user-provided name instead; this is a fallback
     * only for callers that haven't been updated yet.
     */
    public void requestSave() {
        saveAs("untitled");
    }

    /** Loads a previously-saved map design and makes it the current one. */
    public void loadMap(String name) {
        Map loaded = persistenceManager.loadMap(name);
        if (loaded != null) {
            this.currentMap = loaded;
        }
    }
}