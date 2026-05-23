package domain.gameObjects;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import config.GameConfig;
import domain.gameobjects.GenericItem;
import domain.gameobjects.Inventory;

public class InventoryTest {
    /**
     * Test Strategy: 1. Empty inventory satisfies repOk
 *   2. addItem succeeds when not full, returns true
 *   3. addItem fails when full, returns false, size unchanged
 *   4. removeItem removes existing item, returns true
 *   5. removeItem on absent item returns false
 *   6. isFull / isEmpty reflect state correctly
 *   7. getItem returns correct item at index, null for invalid index
 *   8. repOk holds after a sequence of add/remove operations
     */
  

    private Inventory inventory;
    private GenericItem sword;
    private GenericItem potion;

    @BeforeEach
    public void setUp() {
        inventory = new Inventory();
        sword = new GenericItem("sword");
        potion = new GenericItem("potion");
    }
    
    // Test 1: Fresh inventory satisfies the rep invariant
    @Test
    public void testRepOkOnFreshInventory() {
        assertTrue(inventory.repOk(),
                "A newly created Inventory must satisfy the rep invariant");
    }

    // Test 2: addItem returns true and item is retrievable
    @Test
    public void testAddItemSucceeds() {
        assertTrue(inventory.addItem(sword),
                "addItem should return true when inventory is not full");
        assertEquals(sword, inventory.getItem(0),
                "Added item should be at index 0");
        assertTrue(inventory.repOk());
    }

    // Test 3: addItem returns false when inventory is full
    @Test
    public void testAddItemFailsWhenFull() {
        for (int i = 0; i < GameConfig.INVENTORY_MAX_SIZE; i++) {
            inventory.addItem(new GenericItem("item" + i));
        }
        assertTrue(inventory.isFull());
        assertFalse(inventory.addItem(new GenericItem("overflow")),
                "addItem should return false when inventory is full");
        assertEquals(GameConfig.INVENTORY_MAX_SIZE, inventory.getItems().size(),
                "Size must not exceed capacity");
        assertTrue(inventory.repOk());
    }

    // Test 4: removeItem removes an existing item and returns true
    @Test
    public void testRemoveExistingItem() {
        inventory.addItem(sword);
        assertTrue(inventory.removeItem(sword),
                "removeItem should return true for an item that exists");
        assertTrue(inventory.isEmpty(),
                "Inventory should be empty after removing the only item");
        assertTrue(inventory.repOk());
    }

    // Test 5: removeItem returns false for an item not in inventory
    @Test
    public void testRemoveAbsentItemReturnsFalse() {
        assertFalse(inventory.removeItem(sword),
                "removeItem should return false when item is not present");
        assertTrue(inventory.repOk());
    }

    // Test 6: isEmpty and isFull reflect state transitions correctly
    @Test
    public void testIsEmptyAndIsFull() {
        assertTrue(inventory.isEmpty(), "New inventory should be empty");
        assertFalse(inventory.isFull(), "New inventory should not be full");

        for (int i = 0; i < GameConfig.INVENTORY_MAX_SIZE; i++) {
            inventory.addItem(new GenericItem("item" + i));
        }

        assertFalse(inventory.isEmpty(), "Full inventory should not be empty");
        assertTrue(inventory.isFull(), "Inventory should be full at max capacity");
    }

    // Test 7: getItem returns null for out-of-range indices
    @Test
    public void testGetItemInvalidIndex() {
        inventory.addItem(sword);
        assertNull(inventory.getItem(-1), "Negative index should return null");
        assertNull(inventory.getItem(5),  "Out-of-range index should return null");
    }

    // Test 8: repOk holds after a sequence of add and remove operations
    @Test
    public void testRepOkAfterMixedOperations() {
        inventory.addItem(sword);
        inventory.addItem(potion);
        inventory.removeItem(sword);
        inventory.addItem(new GenericItem("gem"));
        assertTrue(inventory.repOk(),
                "Rep invariant must hold after mixed add/remove operations");
    }
}

