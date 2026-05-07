package domain.gameobjects;

import domain.character.Stats;

/**
 * Items that grant stat changes when consumed (eaten/drunk). The
 * restoreStats field describes what the item does on consumption: a
 * health potion has restoreStats.hp = 5; a food item has
 * restoreStats.energy = 10; an elixir might set both.
 *
 * This replaces the old Item.stats overloading where the same field
 * meant "heal amount" for potions and "ATK value" for swords. Now
 * each item type carries semantically appropriate data.
 */
public class Consumable extends Item {

    private Stats restoreStats;

    public Consumable(String type) {
        super(type);
    }

    public Stats getRestoreStats() {
        return restoreStats;
    }

    public void setRestoreStats(Stats restoreStats) {
        this.restoreStats = restoreStats;
    }
}