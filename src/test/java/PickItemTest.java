
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Domain.GameObject;
import Domain.Hero;
import Domain.Item;
import Domain.Map;
import Domain.Obstacle;
import Domain.Stats;
import Technical.GameConfig;

/**
 * Tests for Diagram 8 — Pick an Item
 * Flow: PlayManager.takeItem(x, y) -> Map.getObject(x,y) ->
 * Hero.placeInventory(item)
 * -> Inventory.addItem(item) -> Map.removeObject(x,y)
 */
@DisplayName("Diagram 8: Pick an Item")
class PickItemTest {

    private Map map;
    private Hero hero;

    @BeforeEach
    void setUp() {
        map = new Map();
        map.initializeEmptyMap();

        hero = new Hero();
        Stats stats = new Stats();
        stats.setHp(GameConfig.HERO_STARTING_HP);
        hero.setStats(stats);
        hero.setX(5);
        hero.setY(5);
    }

    @Test
    @DisplayName("Hero picks up an item and it is added to inventory")
    void testPickUpItemAddsToInventory() {
        Item potion = new Item();
        potion.setType("potion");
        potion.setName("red potion");
        potion.setX(5);
        potion.setY(6);
        map.addObject(potion);

        // Simulate takeItem flow
        GameObject obj = map.getObject(5, 6);
        assertNotNull(obj);
        assertTrue(obj instanceof Item);

        boolean success = hero.placeInventory((Item) obj);
        assertTrue(success, "Item should be placed in inventory");

        if (success) {
            map.removeObject(5, 6);
        }

        assertEquals(1, hero.getInventory().getItems().size());
        assertEquals("red potion", hero.getInventory().getItems().get(0).getName());
        assertNull(map.getObject(5, 6), "Item should be removed from map");
    }

    @Test
    @DisplayName("Cannot pick up item when inventory is full")
    void testCannotPickUpWhenInventoryFull() {
        // Fill inventory to max
        for (int i = 0; i < GameConfig.INVENTORY_MAX_SIZE; i++) {
            Item filler = new Item();
            filler.setName("filler_" + i);
            hero.placeInventory(filler);
        }

        assertTrue(hero.getInventory().isFull());

        Item extraItem = new Item();
        extraItem.setType("gem");
        extraItem.setName("diamond");
        extraItem.setX(5);
        extraItem.setY(6);
        map.addObject(extraItem);

        boolean success = hero.placeInventory(extraItem);
        assertFalse(success, "Should not pick up item when inventory is full");

        // Item should still be on the map
        assertNotNull(map.getObject(5, 6), "Item should remain on map");
    }

    @Test
    @DisplayName("Cannot pick up a non-Item object (e.g. Obstacle)")
    void testCannotPickUpObstacle() {
        Obstacle wall = new Obstacle();
        wall.setType("wall");
        wall.setX(6);
        wall.setY(5);
        map.addObject(wall);

        GameObject obj = map.getObject(6, 5);
        assertNotNull(obj);
        assertFalse(obj instanceof Item, "Wall is not an Item");
    }

    @Test
    @DisplayName("Picking up from an empty tile does nothing")
    void testPickUpFromEmptyTile() {
        GameObject obj = map.getObject(0, 0);
        assertNull(obj, "No object on empty tile");
        assertTrue(hero.getInventory().isEmpty(), "Inventory should remain empty");
    }

    @Test
    @DisplayName("Multiple items can be picked up sequentially")
    void testPickUpMultipleItems() {
        Item sword = new Item();
        sword.setType("sword");
        sword.setName("iron sword");
        sword.setX(5);
        sword.setY(6);
        map.addObject(sword);

        Item armor = new Item();
        armor.setType("armor");
        armor.setName("leather armor");
        armor.setX(5);
        armor.setY(7);
        map.addObject(armor);

        hero.placeInventory(sword);
        map.removeObject(5, 6);
        hero.placeInventory(armor);
        map.removeObject(5, 7);

        assertEquals(2, hero.getInventory().getItems().size());
        assertNull(map.getObject(5, 6));
        assertNull(map.getObject(5, 7));
    }
}
