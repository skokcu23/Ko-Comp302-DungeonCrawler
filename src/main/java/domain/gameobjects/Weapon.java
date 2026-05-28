package domain.gameobjects;

import domain.combat.Hitbox;
import domain.character.Character;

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

    /**
     * Constructs the hitbox this weapon produces when its wielder
     * attacks toward the given click coordinates. The attacker's
     * position is read from `attacker`; the click coords give the
     * intended direction.
     *
     * Each concrete weapon defines its own attack geometry — arcs,
     * projectiles, thrusts, etc. — without any special-casing
     * elsewhere in the codebase.
     */
    public abstract Hitbox createAttackHitbox(Character attacker, double clickX, double clickY);
}