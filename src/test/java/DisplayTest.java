
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Domain.Action;
import Domain.GameObject;
import Domain.Item;
import Domain.Map;
import Domain.Obstacle;

/**
 * Tests for Diagram 7 — Display
 * Flow: PlayManager.clickObject(x, y) -> Map.getType(x, y) -> object.getInteractions()
 */
@DisplayName("Diagram 7: Display (Click Object)")
class DisplayTest {

    private Map map;

    @BeforeEach
    void setUp() {
        map = new Map();
        map.initializeEmptyMap();
    }

    @Test
    @DisplayName("getType returns correct type for an occupied tile")
    void testGetTypeReturnsCorrectType() {
        Obstacle wall = new Obstacle();
        wall.setType("wall");
        wall.setName("wall");
        wall.setX(5);
        wall.setY(5);
        map.addObject(wall);

        String type = map.getType(5, 5);
        assertEquals("wall", type);
    }

    @Test
    @DisplayName("getType returns null for an empty tile")
    void testGetTypeReturnsNullForEmpty() {
        String type = map.getType(5, 5);
        assertNull(type);
    }

    @Test
    @DisplayName("getObject returns the correct object")
    void testGetObjectReturnsCorrectObject() {
        Item potion = new Item();
        potion.setType("potion");
        potion.setName("red potion");
        potion.setX(3);
        potion.setY(3);
        map.addObject(potion);

        GameObject obj = map.getObject(3, 3);
        assertNotNull(obj);
        assertEquals("red potion", obj.getName());
    }

    @Test
    @DisplayName("getInteractions returns the action list of an object")
    void testGetInteractionsReturnsList() {
        Item potion = new Item();
        potion.setType("potion");
        potion.setX(1);
        potion.setY(1);

        // Add some actions
        potion.addAction(new Action() {
            public String getActionName() { return "Eat red potion"; }
            public void execute() {}
        });
        potion.addAction(new Action() {
            public String getActionName() { return "Take red potion"; }
            public void execute() {}
        });

        map.addObject(potion);

        GameObject obj = map.getObject(1, 1);
        List<Action> actions = obj.getInteractions();

        assertNotNull(actions);
        assertEquals(2, actions.size());
        assertEquals("Eat red potion", actions.get(0).getActionName());
        assertEquals("Take red potion", actions.get(1).getActionName());
    }

    @Test
    @DisplayName("Object with no actions returns empty list")
    void testNoActionsReturnsEmptyList() {
        Obstacle wall = new Obstacle();
        wall.setType("wall");
        wall.setX(2);
        wall.setY(2);
        map.addObject(wall);

        GameObject obj = map.getObject(2, 2);
        List<Action> actions = obj.getInteractions();

        assertNotNull(actions);
        assertTrue(actions.isEmpty());
    }

    @Test
    @DisplayName("getType returns null for out-of-bounds coordinates")
    void testGetTypeOutOfBounds() {
        String type = map.getType(-1, -1);
        assertNull(type);

        type = map.getType(999, 999);
        assertNull(type);
    }
}
