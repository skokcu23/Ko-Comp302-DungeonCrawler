
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.LevelEditor;
import Domain.Chest;
import Domain.GameObject;
import Domain.Item;
import Domain.Map;
import Domain.Obstacle;
import Domain.Tile;
import Technical.GameConfig;

/**
 * Tests for Diagram 1 — Design Map
 * Flow: LevelEditor.startDesign() -> GameObjectFactory.createMap() ->
 * Map.initializeEmptyMap()
 * LevelEditor.placeObject(type, x, y) -> GameObjectFactory.createObject(type)
 * -> Map.addObject()
 */
@DisplayName("Diagram 1: Design Map")
class DesignMapTest {

    private LevelEditor levelEditor;

    @BeforeEach
    void setUp() {
        levelEditor = new LevelEditor();
    }

    @Test
    @DisplayName("startDesign creates a map with correct dimensions")
    void testStartDesignCreatesMap() {
        levelEditor.startDesign();
        Map map = levelEditor.getCurrentMap();

        assertNotNull(map, "Map should be created after startDesign");
        assertEquals(GameConfig.MAP_DEFAULT_WIDTH, map.getWidth());
        assertEquals(GameConfig.MAP_DEFAULT_HEIGHT, map.getHeight());
    }

    @Test
    @DisplayName("startDesign initializes all tiles as empty")
    void testStartDesignInitializesEmptyTiles() {
        levelEditor.startDesign();
        Map map = levelEditor.getCurrentMap();

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                Tile tile = map.getTile(x, y);
                assertNotNull(tile, "Tile at (" + x + "," + y + ") should exist");
                assertTrue(tile.isEmpty(), "Tile at (" + x + "," + y + ") should be empty");
            }
        }
    }

    @Test
    @DisplayName("placeObject places a wall on the correct tile")
    void testPlaceObjectWall() {
        levelEditor.startDesign();
        levelEditor.placeObject("wall", 5, 3);

        Map map = levelEditor.getCurrentMap();
        Tile tile = map.getTile(5, 3);

        assertFalse(tile.isEmpty(), "Tile should not be empty after placing wall");
        assertEquals("wall", tile.getOccupant().getType());
        assertTrue(tile.getOccupant() instanceof Obstacle);
    }

    @Test
    @DisplayName("placeObject places a chest on the correct tile")
    void testPlaceObjectChest() {
        levelEditor.startDesign();
        levelEditor.placeObject("chest", 10, 10);

        Map map = levelEditor.getCurrentMap();
        GameObject obj = map.getObject(10, 10);

        assertNotNull(obj);
        assertEquals("chest", obj.getType());
        assertTrue(obj instanceof Chest);
    }

    @Test
    @DisplayName("placeObject places an item on the correct tile")
    void testPlaceObjectItem() {
        levelEditor.startDesign();
        levelEditor.placeObject("potion", 2, 7);

        Map map = levelEditor.getCurrentMap();
        GameObject obj = map.getObject(2, 7);

        assertNotNull(obj);
        assertEquals("potion", obj.getType());
        assertTrue(obj instanceof Item);
    }

    @Test
    @DisplayName("Multiple objects can be placed on different tiles")
    void testPlaceMultipleObjects() {
        levelEditor.startDesign();
        levelEditor.placeObject("wall", 0, 0);
        levelEditor.placeObject("potion", 1, 1);
        levelEditor.placeObject("chest", 2, 2);

        Map map = levelEditor.getCurrentMap();
        assertNotNull(map.getObject(0, 0));
        assertNotNull(map.getObject(1, 1));
        assertNotNull(map.getObject(2, 2));
        assertNull(map.getObject(3, 3));
    }

    @Test
    @DisplayName("Placed object coordinates match the tile")
    void testPlacedObjectCoordinates() {
        levelEditor.startDesign();
        levelEditor.placeObject("sword", 15, 20);

        GameObject obj = levelEditor.getCurrentMap().getObject(15, 20);
        assertEquals(15, obj.getX());
        assertEquals(20, obj.getY());
    }
}
