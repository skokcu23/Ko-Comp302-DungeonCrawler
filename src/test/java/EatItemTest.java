
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Domain.Hero;
import Domain.Item;
import Domain.Stats;
import Technical.GameConfig;

/**
 * Tests for Diagram 10 — Eat Item
 * Flow: PlayManager.clickEat() -> Item.getStats() -> Hero.updateStats(stats)
 *       -> Inventory.removeItem(item)
 */
@DisplayName("Diagram 10: Eat Item")
class EatItemTest {

    private Hero hero;

    @BeforeEach
    void setUp() {
        hero = new Hero();
        Stats heroStats = new Stats();
        heroStats.setHp(GameConfig.HERO_STARTING_HP);
        heroStats.setMana(GameConfig.HERO_STARTING_MANA);
        heroStats.setStr(10);
        heroStats.setDef(GameConfig.HERO_STARTING_DEF);
        heroStats.setEnergy(GameConfig.HERO_STARTING_ENERGY);
        hero.setStats(heroStats);
    }

    @Test
    @DisplayName("Eating a health potion increases hero HP")
    void testEatHealthPotion() {
        Item potion = new Item();
        potion.setType("potion");
        potion.setName("health potion");
        Stats potionStats = new Stats();
        potionStats.setHp(5);
        potion.setStats(potionStats);

        hero.placeInventory(potion);

        int hpBefore = hero.getStats().getHp();
        Stats stats = potion.getStats();
        boolean success = hero.updateStats(stats);

        assertTrue(success);
        assertEquals(hpBefore + 5, hero.getStats().getHp(),
                "HP should increase by potion value");
    }

    @Test
    @DisplayName("Eating a mana potion increases hero Mana")
    void testEatManaPotion() {
        Item manaPotion = new Item();
        manaPotion.setType("potion");
        manaPotion.setName("mana potion");
        Stats potionStats = new Stats();
        potionStats.setMana(20);
        manaPotion.setStats(potionStats);

        hero.placeInventory(manaPotion);

        int manaBefore = hero.getStats().getMana();
        hero.updateStats(manaPotion.getStats());

        assertEquals(manaBefore + 20, hero.getStats().getMana());
    }

    @Test
    @DisplayName("Eating food increases hero Energy")
    void testEatFood() {
        Item food = new Item();
        food.setType("food");
        food.setName("apple");
        Stats foodStats = new Stats();
        foodStats.setEnergy(15);
        food.setStats(foodStats);

        hero.placeInventory(food);

        int energyBefore = hero.getStats().getEnergy();
        hero.updateStats(food.getStats());

        assertEquals(energyBefore + 15, hero.getStats().getEnergy());
    }

    @Test
    @DisplayName("Consumed item is removed from inventory after eating")
    void testConsumedItemRemovedFromInventory() {
        Item potion = new Item();
        potion.setType("potion");
        potion.setName("red potion");
        Stats potionStats = new Stats();
        potionStats.setHp(3);
        potion.setStats(potionStats);

        hero.placeInventory(potion);
        assertEquals(1, hero.getInventory().getItems().size());

        hero.updateStats(potion.getStats());
        hero.getInventory().removeItem(potion);

        assertEquals(0, hero.getInventory().getItems().size(),
                "Consumed item should be removed from inventory");
    }

    @Test
    @DisplayName("updateStats with null stats returns false")
    void testUpdateStatsWithNullReturnsFalse() {
        boolean result = hero.updateStats(null);
        assertFalse(result);
    }

    @Test
    @DisplayName("Item with multiple stat effects applies all of them")
    void testMultipleStatEffects() {
        Item superPotion = new Item();
        superPotion.setType("potion");
        superPotion.setName("super potion");
        Stats potionStats = new Stats();
        potionStats.setHp(3);
        potionStats.setMana(10);
        potionStats.setEnergy(5);
        superPotion.setStats(potionStats);

        int hpBefore = hero.getStats().getHp();
        int manaBefore = hero.getStats().getMana();
        int energyBefore = hero.getStats().getEnergy();

        hero.updateStats(superPotion.getStats());

        assertEquals(hpBefore + 3, hero.getStats().getHp());
        assertEquals(manaBefore + 10, hero.getStats().getMana());
        assertEquals(energyBefore + 5, hero.getStats().getEnergy());
    }

    @Test
    @DisplayName("Eating item with zero stats does not change hero stats")
    void testEatZeroStatsItem() {
        Item emptyItem = new Item();
        emptyItem.setType("gem");
        emptyItem.setName("shiny gem");
        Stats emptyStats = new Stats();  // all zeros by default
        emptyItem.setStats(emptyStats);

        int hpBefore = hero.getStats().getHp();
        int manaBefore = hero.getStats().getMana();
        int energyBefore = hero.getStats().getEnergy();

        hero.updateStats(emptyItem.getStats());

        assertEquals(hpBefore, hero.getStats().getHp());
        assertEquals(manaBefore, hero.getStats().getMana());
        assertEquals(energyBefore, hero.getStats().getEnergy());
    }
}
