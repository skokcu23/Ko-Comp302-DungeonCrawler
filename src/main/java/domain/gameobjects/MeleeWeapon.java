package domain.gameobjects;

/**
 * Weapons used in melee combat: sword, dagger, club, etc. Damage is
 * applied immediately to a target in the 3x3 grid around the attacker.
 */
public class MeleeWeapon extends Weapon {

    public MeleeWeapon(String type, int atk, double cooldownSeconds) {
        super(type, atk, cooldownSeconds);
    }
}