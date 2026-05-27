package domain.gameobjects;

/**
 * Wearable ring. Stays in inventory when equipped.
 * Equipping adds strBonus to the hero's STR; replacing removes the old
 * bonus first (same swap model as Weapon / Armor).
 */
public class Ring extends Item {

    private final int strBonus;

    public Ring(String type, int strBonus) {
        super(type);
        this.strBonus = strBonus;
    }

    /** STR points added to the hero when this ring is equipped. */
    public int getStrBonus() {
        return strBonus;
    }
}
