
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.PlayManager;
import Domain.GameObject;
import Domain.Item;
import Domain.Map;
import Domain.Obstacle;
import Technical.GameConfig;

/**
 * Tests for Diagram 3 — Load Map
 * Flow: PlayManager.requestLoad(mapName) -> PersistenceManager.loadMap()
 *       -> createMap + initializeEmptyMap + readJson + createObjects + placeItems
 */
@DisplayName("Diagram 3: Load Map")
class LoadMapTest {

    private PlayManager playManager;
    private String testFileName = "test_load_map.json";

    @BeforeEach
    void setUp() throws IOException {
        playManager = new PlayManager();

        // Create a test JSON file with known objects
        String json = "{\n" +
                "  \"width\": 32,\n" +
                "  \"height\": 32,\n" +
                "  \"objects\": [\n" +
                "    {\"name\": \"wall\", \"type\": \"wall\", \"x\": 2, \"y\": 3},\n" +
                "    {\"name\": \"potion\", \"type\": \"potion\", \"x\": 5, \"y\": 7}\n" +
                "  ]\n" +
                "}";

        try (FileWriter writer = new FileWriter(testFileName)) {
            writer.write(json);
        }
    }

    @Test
    @DisplayName("requestLoad creates a map from a saved JSON file")
    void testRequestLoadCreatesMap() {
        playManager.requestLoad(testFileName);
        Map map = playManager.getCurrentMap();

        assertNotNull(map, "Map should be loaded");
        assertEquals(GameConfig.MAP_DEFAULT_WIDTH, map.getWidth());
    }

    @Test
    @DisplayName("Loaded map contains the objects from JSON")
    void testLoadedMapContainsObjects() {
        playManager.requestLoad(testFileName);
        Map map = playManager.getCurrentMap();

        GameObject wall = map.getObject(2, 3);
        assertNotNull(wall, "Wall should be at (2, 3)");
        assertEquals("wall", wall.getType());
        assertTrue(wall instanceof Obstacle);

        GameObject potion = map.getObject(5, 7);
        assertNotNull(potion, "Potion should be at (5, 7)");
        assertEquals("potion", potion.getType());
        assertTrue(potion instanceof Item);
    }

    @Test
    @DisplayName("Tiles without objects remain empty after load")
    void testEmptyTilesAfterLoad() {
        playManager.requestLoad(testFileName);
        Map map = playManager.getCurrentMap();

        assertNull(map.getObject(0, 0), "Tile (0,0) should be empty");
        assertNull(map.getObject(10, 10), "Tile (10,10) should be empty");
    }

    @Test
    @DisplayName("Loading nonexistent file results in empty map")
    void testLoadNonexistentFile() {
        playManager.requestLoad("nonexistent_file.json");
        Map map = playManager.getCurrentMap();

        assertNotNull(map, "Map should still be created even if file not found");
        // All tiles should be empty
        assertNull(map.getObject(2, 3));
    }

    @org.junit.jupiter.api.AfterEach
    void cleanup() {
        new File(testFileName).delete();
    }
}
