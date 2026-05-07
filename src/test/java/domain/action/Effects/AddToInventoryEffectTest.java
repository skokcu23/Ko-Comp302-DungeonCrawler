package domain.action.Effects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.GameConfig;
import domain.action.ActionContext;
import domain.action.effects.AddToInventoryEffect;
import domain.character.Hero;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.gameobjects.Obstacle;
import domain.world.FakeWorld;

class AddToInventoryEffectTest {

    private FakeWorld world;
    private Hero hero;
    private AddToInventoryEffect effect;

    @BeforeEach
    void setUp() {
        world = new FakeWorld();
        hero = new Hero();
        hero.setInventory(new Inventory());
        world.setHero(hero);
        effect = new AddToInventoryEffect();
    }

    @Test
    void canApply_returnsTrue_whenInventoryHasSpace() {
        Item item = new Item(null);
        ActionContext ctx = new ActionContext(item, hero, world);

        assertTrue(effect.canApply(ctx));
    }

    @Test
    void canApply_returnsFalse_whenTargetIsNotItem() {
        // Obstacles aren't Items — they shouldn't be addable to inventory.
        Obstacle wall = new Obstacle(null);
        ActionContext ctx = new ActionContext(wall, hero, world);

        assertFalse(effect.canApply(ctx));
    }

    @Test
    void canApply_returnsFalse_whenInventoryIsFull() {
        // Fill inventory to max capacity.
        for (int i = 0; i < GameConfig.INVENTORY_MAX_SIZE; i++) {
            hero.getInventory().addItem(new Item(null));
        }
        Item overflow = new Item(null);
        ActionContext ctx = new ActionContext(overflow, hero, world);

        assertFalse(effect.canApply(ctx));
    }

    @Test
    void canApply_returnsFalse_whenHeroIsNull() {
        FakeWorld worldWithNoHero = new FakeWorld();
        Item item = new Item(null);
        ActionContext ctx = new ActionContext(item, hero, worldWithNoHero);

        assertFalse(effect.canApply(ctx));
    }

    @Test
    void apply_addsItemToInventory() {
        Item item = new Item(null);
        item.setName("test_potion");
        ActionContext ctx = new ActionContext(item, hero, world);

        effect.apply(ctx);

        assertEquals(1, hero.getInventory().getItems().size());
        assertEquals(item, hero.getInventory().getItems().get(0));
    }
}