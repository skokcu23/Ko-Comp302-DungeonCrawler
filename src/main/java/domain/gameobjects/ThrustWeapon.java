package domain.gameobjects;

import config.GameConfig;
import domain.combat.Hitbox;
import domain.combat.motion.StaticMotion;
import domain.combat.policy.HitEachOncePolicy;
import domain.combat.shape.RectangleShape;
import domain.character.Character;

/**
 * Weapons that attack in a forward thrust rather than a swing arc.
 * Dagger (short/fast) and spear (long/slower) use this class.
 * The hitbox is a RectangleShape extending forward from the attacker.
 */
public class ThrustWeapon extends Weapon {

    private final double thrustLength;
    private final double thrustWidth;

    public ThrustWeapon(String type, int atk, double cooldownSeconds,
                        double thrustLength, double thrustWidth) {
        super(type, atk, cooldownSeconds);
        this.thrustLength = thrustLength;
        this.thrustWidth = thrustWidth;
    }

    @Override
    public Hitbox createAttackHitbox(Character attacker, double clickX, double clickY) {
        double angle = Math.atan2(clickY - attacker.getY(), clickX - attacker.getX());

        return new Hitbox(
                attacker,
                getAtk(),
                new RectangleShape(thrustLength, thrustWidth),
                new StaticMotion(),
                new HitEachOncePolicy(),
                "thrust:" + getType(),
                attacker.getX(),
                attacker.getY(),
                angle,
                GameConfig.MELEE_HITBOX_LIFETIME_SECONDS,
                true);
    }
}
