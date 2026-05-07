package domain.character;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.gameobjects.Inventory;
import domain.gameobjects.Item;

/**
 * Verifies the invariant: hero.equippedWeapon never points at an item
 * that isn't in the hero's inventory. When an item is removed from
 * inventory and that item was equipped, the equipment pointer clears.
 */
class HeroEquipmentCoherenceTest {

    private Hero hero;

    @BeforeEach
    void setUp() {
        hero = new Hero();
        hero.setInventory(new Inventory());
    }

    @Test
    void removeFromInventory_clearsEquippedPointer_whenRemovingEquippedItem() {
        Item sword = new Item();
        hero.getInventory().addItem(sword);
        hero.setEquippedWeapon(sword);

        hero.removeFromInventory(sword);

        assertNull(hero.getEquippedWeapon(),
                "Equipment pointer should clear when equipped item is removed");
        assertFalse(hero.getInventory().getItems().contains(sword));
    }

    @Test
    void removeFromInventory_keepsEquippedPointer_whenRemovingDifferentItem() {
        Item sword = new Item();
        Item potion = new Item();
        hero.getInventory().addItem(sword);
        hero.getInventory().addItem(potion);
        hero.setEquippedWeapon(sword);

        hero.removeFromInventory(potion);

        assertSame(sword, hero.getEquippedWeapon(),
                "Removing an unrelated item should not affect equipment");
    }

    @Test
    void removeFromInventory_returnsFalse_whenItemNotPresent() {
        // Items not in inventory can't be removed; equipment pointer
        // unaffected either way.
        Item ghost = new Item();

        boolean removed = hero.removeFromInventory(ghost);

        assertFalse(removed);
    }
}