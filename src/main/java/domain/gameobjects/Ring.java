package domain.gameobjects;

import config.GameConfig;

/**
 * Equipment item that grants a STR bonus while worn. Equipped via the
 * WEAR action — see EquipRingEffect for the equip/unequip logic.
 *
 * Currently all rings grant a fixed STR bonus from GameConfig. Future
 * rings could carry per-instance bonus values (a "Ring of Great Strength"
 * with +5 STR vs a regular ring with +2), which would be a constructor
 * parameter then.
 */
public class Ring extends Item {

    private final int strBonus;
    private final int defBonus;

    public Ring(String type) {
        this(type, GameConfig.RING_STR_BONUS, 0);
    }

    public Ring(String type, int strBonus, int defBonus) {
        super(type);
        this.strBonus = strBonus;
        this.defBonus = defBonus;
    }

    public int getStrBonus() {
        return strBonus;
    }

    public int getDefBonus() {
        return defBonus;
    }
}