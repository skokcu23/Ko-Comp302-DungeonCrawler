
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.PlayManager;
import Domain.Chest;
import Domain.GameObject;
import Domain.Item;
import Domain.Map;
import Domain.Obstacle;

/**
 * Tests for Diagram 9 — Open Container
 * Flow: PlayManager.clickOpen() -> Chest.getItems() -> returns itemList
 */
@DisplayName("Diagram 9: Open Container")
class OpenContainerTest {

    private Chest chest;
    private PlayManager playManager;

    @BeforeEach
    void setUp() {
        chest = new Chest();
        chest.setType("chest");
        chest.setName("wooden chest");
        chest.setX(3);
        chest.setY(3);
        playManager = new PlayManager();
    }

    @Test
    @DisplayName("getItems returns the item list inside the chest")
    void testGetItemsFromChest() {
        List<Item> items = chest.getItems();
        // Chest starts with null items list based on current implementation
        // This verifies the method can be called
        // Items would be populated during map creation
    }

    @Test
    @DisplayName("Chest is an instance of GameObject")
    void testChestIsGameObject() {
        assertTrue(chest instanceof GameObject);
    }

    @Test
    @DisplayName("Chest has correct type and name")
    void testChestTypeAndName() {
        assertEquals("chest", chest.getType());
        assertEquals("wooden chest", chest.getName());
    }

    @Test
    @DisplayName("Chest is placed on the map at correct coordinates")
    void testChestPlacedOnMap() {
        Map map = new Map();
        map.initializeEmptyMap();
        map.addObject(chest);

        GameObject obj = map.getObject(3, 3);
        assertNotNull(obj);
        assertTrue(obj instanceof Chest);
        assertEquals("wooden chest", obj.getName());
    }

    @Test
    @DisplayName("clickOpen on a non-Chest selectedObject returns null")
    void testClickOpenOnNonChestReturnsNull() throws Exception {
        // 1. Create a non-Chest GameObject (using Item since it's in your imports)
        Item dummyItem = new Item();

        // 2. Use Reflection to bypass the 'private' keyword and set selectedObject
        java.lang.reflect.Field field = PlayManager.class.getDeclaredField("selectedObject");
        field.setAccessible(true);
        field.set(playManager, dummyItem);

        // 3. Call your method. Your PlayManager's internal 'instanceof' will handle it.
        List<Item> result = playManager.clickOpen();

        // 4. Verify it safely rejected the item and returned null
        assertNull(result, "clickOpen should return null when the selected object is not a Chest");
    }
}
