package domain.action.Effects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.action.ActionContext;
import domain.action.effects.EquipWeaponEffect;
import domain.character.Hero;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.world.FakeWorld;

class EquipWeaponEffectTest {

    private FakeWorld world;
    private Hero hero;
    private EquipWeaponEffect effect;

    @BeforeEach
    void setUp() {
        world = new FakeWorld();
        hero = new Hero();
        hero.setInventory(new Inventory());
        world.setHero(hero);
        effect = new EquipWeaponEffect();
    }

    @Test
    void canApply_returnsTrue_whenWeaponIsInInventory() {
        Item sword = new Item(null);
        hero.getInventory().addItem(sword);
        ActionContext ctx = new ActionContext(sword, hero, world);

        assertTrue(effect.canApply(ctx));
    }

    @Test
    void canApply_returnsFalse_whenWeaponIsNotInInventory() {
        // Per spec: must pick up before equipping. A weapon on the ground
        // (not in inventory) can't be equipped directly.
        Item sword = new Item(null);
        ActionContext ctx = new ActionContext(sword, hero, world);

        assertFalse(effect.canApply(ctx));
    }

    @Test
    void canApply_returnsFalse_whenAlreadyEquipped() {
        // Quality of life: re-equipping the active weapon is a no-op
        // and shouldn't appear in the action menu.
        Item sword = new Item(null);
        hero.getInventory().addItem(sword);
        hero.setEquippedWeapon(sword);
        ActionContext ctx = new ActionContext(sword, hero, world);

        assertFalse(effect.canApply(ctx));
    }

    @Test
    void apply_setsEquippedWeapon() {
        Item sword = new Item(null);
        hero.getInventory().addItem(sword);
        ActionContext ctx = new ActionContext(sword, hero, world);

        effect.apply(ctx);

        assertSame(sword, hero.getEquippedWeapon());
    }

    @Test
    void apply_leavesItemInInventory() {
        // Critical spec requirement: "Equipped weapon keeps occupying
        // space on the inventory."
        Item sword = new Item(null);
        hero.getInventory().addItem(sword);
        ActionContext ctx = new ActionContext(sword, hero, world);

        effect.apply(ctx);

        assertTrue(hero.getInventory().getItems().contains(sword),
                "Equipped weapon must remain in inventory");
        assertEquals(1, hero.getInventory().getItems().size());
    }

    @Test
    void apply_replacesPreviouslyEquippedWeapon() {
        // Per spec: "Equipping another weapon automatically unequips
        // the current one."
        Item oldWeapon = new Item(null);
        Item newWeapon = new Item(null);
        hero.getInventory().addItem(oldWeapon);
        hero.getInventory().addItem(newWeapon);
        hero.setEquippedWeapon(oldWeapon);

        ActionContext ctx = new ActionContext(newWeapon, hero, world);
        effect.apply(ctx);

        assertSame(newWeapon, hero.getEquippedWeapon());
        // Old weapon stays in inventory, just no longer equipped.
        assertTrue(hero.getInventory().getItems().contains(oldWeapon));
        assertTrue(hero.getInventory().getItems().contains(newWeapon));
    }
}