package domain.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.action.effects.ConsumeStatBonusEffect;
import domain.action.effects.RemoveFromInventoryEffect;
import domain.character.Hero;
import domain.character.Stats;
import domain.gameobjects.GameObject;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.world.FakeWorld;
import factory.GameObjectFactory;

/**
 * Integration tests for Actions.EAT.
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

        // Create potion and GIVE IT STATS so ConsumeStatBonusEffect.canApply() passes
        potion = new Item("potion");
        potion.setName("health potion");
        Stats potionStats = new Stats();
        potionStats.setHp(5); // Potion heals for 5
        potion.setStats(potionStats);

        // Potion sits in the hero's inventory
        hero.getInventory().addItem(potion);
    }

    // === Layer-by-layer tests: which step is broken if EAT misbehaves ===

    @Test
    void layerTest_modifyStatEffect_changesHp() {
        ConsumeStatBonusEffect heal = new ConsumeStatBonusEffect();
        ActionContext ctx = new ActionContext(potion, hero, world);

        assertTrue(heal.canApply(ctx), "ConsumeStatBonusEffect precondition failed (does potion have stats?)");
        heal.apply(ctx);

        assertEquals(15, hero.getStats().getHp(), "ConsumeStatBonusEffect did not increase HP by 5");
    }

    @Test
    void layerTest_removeFromInventoryEffect_removesItem() {
        RemoveFromInventoryEffect remove = new RemoveFromInventoryEffect();
        ActionContext ctx = new ActionContext(potion, hero, world);

        assertTrue(remove.canApply(ctx), "RemoveFromInventoryEffect precondition failed");
        remove.apply(ctx);

        assertFalse(hero.getInventory().getItems().contains(potion),
                "RemoveFromInventoryEffect did not remove the potion");
    }

    // === End-to-end tests on Actions.EAT ===

    @Test
    void eat_increasesHpAndRemovesItem() {
        ActionContext ctx = new ActionContext(potion, hero, world);

        assertTrue(Actions.EAT.canExecute(ctx), "EAT precondition unexpectedly false on a fresh potion");

        Actions.EAT.execute(ctx);

        assertEquals(15, hero.getStats().getHp(), "HP did not increase after EAT");
        assertFalse(hero.getInventory().getItems().contains(potion), "Potion still in inventory after EAT");
    }

    @Test
    void eat_failsCleanly_whenItemNotInInventory() {
        Item ghostItem = new Item("potion");
        Stats ghostStats = new Stats();
        ghostStats.setHp(5);
        ghostItem.setStats(ghostStats);

        ActionContext ctx = new ActionContext(ghostItem, hero, world);

        assertFalse(Actions.EAT.canExecute(ctx), "EAT should refuse to execute if item is not in inventory");
        Actions.EAT.execute(ctx); // no-op

        assertEquals(10, hero.getStats().getHp(), "HP changed even though EAT precondition was false");
    }

    @Test
    void eat_isAttachedToFoodItems() {
        GameObjectFactory factory = new GameObjectFactory();
        GameObject food = factory.createObject("food");

        boolean hasEat = false;
        for (Action a : food.getInteractions()) {
            if ("eat".equals(a.getActionName())) {
                hasEat = true;
                break;
            }
        }
        assertTrue(hasEat, "food item created by factory does not have EAT action attached");
    }
}