package Domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Domain.Effects.ModifyStatEffect;
import Domain.Effects.RemoveFromInventoryEffect;

/**
 * Integration tests for Actions.EAT.
 *
 * If EAT appears broken in-game and the bug isn't UI-related, exactly one
 * of these tests should fail and pinpoint the layer at fault:
 * - layerTest_modifyStatEffect_changesHp: ModifyStatEffect itself is broken
 * - layerTest_removeFromInventoryEffect_removesItem: removal is broken
 * - eat_increasesHpAndRemovesItem: the composite chain is broken
 * - eat_failsCleanly_whenItemNotInInventory: the precondition gate is broken
 *
 * If all of these pass and EAT still appears broken in-game, the bug is
 * NOT in the action system — it's in the UI (e.g. screen not repainting),
 * the wiring (e.g. Actions.EAT not attached to the item type the player
 * clicked), or in input routing (the click didn't reach showActionMenu).
 */
class EatActionIntegrationTest {

    private FakeWorld world;
    private Hero hero;
    private Item potion;

    @BeforeEach
    void setUp() {
        world = new FakeWorld();
        hero = new Hero();
        hero.setInventory(new Inventory());
        world.setHero(hero);

        // Hero starts at known HP so we can assert exact deltas.
        hero.getStats().setHp(10);

        // Potion sits in the hero's inventory — EAT consumes from inventory,
        // not from the map.
        potion = new Item(null);
        potion.setName("red potion");
        hero.getInventory().addItem(potion);
    }

    // === Layer-by-layer tests: which step is broken if EAT misbehaves ===

    @Test
    void layerTest_modifyStatEffect_changesHp() {
        // Isolates step 1 of the EAT chain. If this fails, the bug is in
        // ModifyStatEffect or in Stats.modifyBy.
        ModifyStatEffect heal = new ModifyStatEffect(
                ModifyStatEffect.Affects.SOURCE, StatType.HP, +5);
        ActionContext ctx = new ActionContext(potion, hero, world);

        assertTrue(heal.canApply(ctx));
        heal.apply(ctx);

        assertEquals(15, hero.getStats().getHp(),
                "ModifyStatEffect did not increase HP by 5");
    }

    @Test
    void layerTest_removeFromInventoryEffect_removesItem() {
        // Isolates step 2 of the EAT chain. If this fails, the bug is in
        // RemoveFromInventoryEffect or in Inventory.removeItem.
        RemoveFromInventoryEffect remove = new RemoveFromInventoryEffect();
        ActionContext ctx = new ActionContext(potion, hero, world);

        assertTrue(remove.canApply(ctx));
        remove.apply(ctx);

        assertFalse(hero.getInventory().getItems().contains(potion),
                "RemoveFromInventoryEffect did not remove the potion");
    }

    // === End-to-end tests on Actions.EAT ===

    @Test
    void eat_increasesHpAndRemovesItem() {
        // The full EAT path. If layer tests above pass but this fails,
        // the bug is in CompositeAction or in how Actions.EAT is wired.
        ActionContext ctx = new ActionContext(potion, hero, world);

        assertTrue(Actions.EAT.canExecute(ctx),
                "EAT precondition unexpectedly false on a fresh potion");

        Actions.EAT.execute(ctx);

        assertEquals(15, hero.getStats().getHp(),
                "HP did not increase after EAT");
        assertFalse(hero.getInventory().getItems().contains(potion),
                "Potion still in inventory after EAT");
    }

    @Test
    void eat_failsCleanly_whenItemNotInInventory() {
        // Item never added to inventory — EAT should refuse and not
        // touch HP. If HP changes here, the precondition gate isn't working.
        Item ghostItem = new Item(null);
        ActionContext ctx = new ActionContext(ghostItem, hero, world);

        assertFalse(Actions.EAT.canExecute(ctx));
        Actions.EAT.execute(ctx); // no-op

        assertEquals(10, hero.getStats().getHp(),
                "HP changed even though EAT precondition was false");
    }

    @Test
    void eat_isAttachedToFoodItems() {
        // Verifies the wiring in GameObjectFactory.
        // The "food" type is documented as having EAT in the factory.
        Domain.GameObjectFactory factory = new Domain.GameObjectFactory();
        GameObject food = factory.createObject("food");

        boolean hasEat = false;
        for (Action a : food.getInteractions()) {
            if ("eat".equals(a.getActionName())) {
                hasEat = true;
                break;
            }
        }
        assertTrue(hasEat,
                "food item created by factory does not have EAT action attached");
    }
}
