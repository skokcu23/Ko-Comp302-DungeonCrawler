
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.LevelEditor;
import Domain.GameObject;
import Domain.Map;
import Domain.Tile;
import Technical.GameConfig;

/**
 * Tests for Diagram 4 — Randomly Place Items
 * Flow: LevelEditor.randomlyPlaceItems(count) -> Map.getEmptyTiles()
 * -> GameObjectFactory.createRandomItem(n) -> Map.addObject() for each
 */
@DisplayName("Diagram 4: Randomly Place Items")
class RandomlyPlaceItemsTest {

    private LevelEditor levelEditor;

    @BeforeEach
    void setUp() {
        levelEditor = new LevelEditor();
        levelEditor.startDesign();
    }

    @Test
    @DisplayName("randomlyPlaceItems places the correct number of items")
    void testCorrectNumberOfItemsPlaced() {
        int itemCount = 5;
        levelEditor.randomlyPlaceItems(itemCount);

        Map map = levelEditor.getCurrentMap();
        int placedCount = 0;
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (!map.getTile(x, y).isEmpty()) {
                    placedCount++;
                }
            }
        }

        assertEquals(itemCount, placedCount, "Exactly " + itemCount + " items should be placed");
    }

    @Test
    @DisplayName("Placed items have valid types from GameConfig.ITEM_TYPES")
    void testPlacedItemsHaveValidTypes() {
        levelEditor.randomlyPlaceItems(10);

        Map map = levelEditor.getCurrentMap();
        List<String> validTypes = Arrays.asList(GameConfig.ITEM_TYPES);

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                Tile tile = map.getTile(x, y);
                if (!tile.isEmpty()) {
                    String type = tile.getOccupant().getType();
                    assertTrue(validTypes.contains(type),
                            "Type '" + type + "' should be in ITEM_TYPES");
                }
            }
        }
    }

    @Test
    @DisplayName("Items are placed on different tiles (no overlaps)")
    void testNoOverlappingPlacements() {
        levelEditor.randomlyPlaceItems(20);

        Map map = levelEditor.getCurrentMap();
        int placedCount = 0;
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (!map.getTile(x, y).isEmpty()) {
                    placedCount++;
                }
            }
        }

        assertEquals(20, placedCount, "Each item should be on a unique tile");
    }

    @Test
    @DisplayName("Placed items have correct coordinates matching their tile")
    void testItemCoordinatesMatchTile() {
        levelEditor.randomlyPlaceItems(5);

        Map map = levelEditor.getCurrentMap();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                Tile tile = map.getTile(x, y);
                if (!tile.isEmpty()) {
                    GameObject obj = tile.getOccupant();
                    assertEquals(x, obj.getX(), "Object X should match tile X");
                    assertEquals(y, obj.getY(), "Object Y should match tile Y");
                }
            }
        }
    }
}
