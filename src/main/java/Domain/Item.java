package Domain;

public class Item extends GameObject {

    private String type;
    private Stats stats;

    public Item() {
    }

    // From Diagram 10 (Eat Item): returns the stats of the item
    public Stats getStats() {
        return stats;
    } // was: return null

    public void setStats(Stats stats) {
        this.stats = stats;
    } // was: empty body
}
