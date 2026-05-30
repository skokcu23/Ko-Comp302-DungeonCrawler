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
     * Random fill per spec: 5 random items on empty tiles. The
     * container-fill mechanic (8+/10 roll for nested items) and the
     * hidden-item-in-searchable-location are deferred to the
     * DesignScreen's "Random Fill" button — see the controller method
     * for those.
     */
    public void randomlyPlaceItems(int itemCount) {
        if (currentMap == null)
            return;

        List<int[]> emptyTiles = currentMap.getEmptyTiles();
        List<GameObject> items = gameObjectFactory.createRandomItem(itemCount);
        Collections.shuffle(emptyTiles);

        for (GameObject item : items) {
            if (emptyTiles.isEmpty())
                break;
            int[] tile = emptyTiles.remove(0);
            item.setTileX(tile[0]);
            item.setTileY(tile[1]);
            currentMap.addObject(item);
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