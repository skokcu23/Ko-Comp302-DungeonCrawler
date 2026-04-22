package Controller;

import java.util.List;

import Domain.GameObject;
import Domain.GameObjectFactory;
import Domain.Map;
import Technical.PersistenceManager;

public class LevelEditor {

    private Map currentMap;
    private GameObjectFactory gameObjectFactory;
    private PersistenceManager persistenceManager;

    public LevelEditor() {
        this.gameObjectFactory = new GameObjectFactory();
        this.persistenceManager = new PersistenceManager(gameObjectFactory);
    }

    // From Diagram 1 (Design Map): called by anonymous to start the design process
    // 1. Uses factory to create a Map (composite property of LevelEditor)
    // 2. Calls initializeEmptyMap() on the map to fill grid with empty Tile objects
    public void startDesign() {
        currentMap = new Map();
        currentMap.initializeEmptyMap();
    }

    // REPLACE the existing placeObject method:
    public void placeObject(String type, int mouseX, int mouseY) {
        // Convert pixel click to tile coordinates
        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        GameObject createdObject = gameObjectFactory.createObject(type);
        createdObject.setTileX(tileX);
        createdObject.setTileY(tileY);
        currentMap.addObject(createdObject);
    }

    // From Diagram 2 (Save Map): called by anonymous
    // Delegates to PersistenceManager.saveMap which serializes and writes to file
    public void requestSave() {
        persistenceManager.saveMap(currentMap);
    }

    // From Diagram 4 (Randomly Place Items): places itemCount random items on the
    // map
    // 1. Gets all empty tiles from the map
    // 2. Asks factory to create itemCount random items
    // 3. For each created item, picks a random empty tile, assigns its coordinates,
    // and calls map.addObject to place it on the grid
    public void randomlyPlaceItems(int itemCount) {
        List<int[]> emptyTiles = currentMap.getEmptyTiles();
        List<GameObject> createdItemsList = gameObjectFactory.createRandomItem(itemCount);

        for (GameObject item : createdItemsList) {
            if (emptyTiles.isEmpty()) {
                break;
            }
            int[] chosenTile = emptyTiles.removeFirst();
            item.setTileX(chosenTile[0]);
            item.setTileY(chosenTile[1]);
            currentMap.addObject(item);
        }
    }

    public Map getCurrentMap() {
        return currentMap;
    }
}
