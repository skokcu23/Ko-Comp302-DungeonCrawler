package domain.gameobjects;

/**
 * Abstract base for all weapons. Holds attack power and cooldown,
 * which all weapons share. Concrete subclasses (MeleeWeapon, future
 * RangedWeapon) commit to a weapon style and may add their own data.
 *
 * The hero equips a Weapon (not an Item) — this is the type-safety win
 * over the old design: you cannot equip a potion as a weapon.
 */
public abstract class Weapon extends Item {

    private final int atk;
    private final double cooldownSeconds;

    public Weapon(String type, int atk, double cooldownSeconds) {
        super(type);
        this.atk = atk;
        this.cooldownSeconds = cooldownSeconds;
    }

    public int getAtk() {
        return atk;
    }

    public double getCooldownSeconds() {
        return cooldownSeconds;
    }
}