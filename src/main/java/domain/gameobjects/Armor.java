package domain.gameobjects;

/**
 * Wearable armor piece. Stays in inventory when equipped (same model as
 * Weapon). Equipping it adds defBonus to the hero's DEF; unequipping /
 * replacing it removes that bonus first.
 *
 * Mirrors the Weapon hierarchy: Armor extends Item, has a single stat
 * field (defBonus), and is equipped via EquipArmorEffect rather than
 * consumed.
 */
public class Armor extends Item {

    private final int defBonus;

    public Armor(String type, int defBonus) {
        super(type);
        this.defBonus = defBonus;
    }

    /** DEF points added to the hero when this armor is equipped. */
    public int getDefBonus() {
        return defBonus;
    }
}
