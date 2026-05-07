package domain.gameobjects;

import domain.character.Stats;

public class Item extends GameObject {

    private Stats stats;

    public Item() {
    }

    public Item(String type) {
        this.setType(type);
        this.setName(type);

    }

    // From Diagram 10 (Eat Item): returns the stats of the item
    public Stats getStats() {
        return stats;
    } // was: return null

    public void setStats(Stats stats) {
        this.stats = stats;
    } // was: empty body
}
