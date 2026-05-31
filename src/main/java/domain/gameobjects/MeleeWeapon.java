package domain.gameobjects;

import config.GameConfig;
import domain.combat.Hitbox;
import domain.combat.motion.StaticMotion;
import domain.combat.policy.HitEachOncePolicy;
import domain.combat.shape.ArcShape;
import domain.character.Character;

/**
 * Weapons used in melee combat: sword, dagger, club, etc. Damage is
 * applied immediately to a target in the 3x3 grid around the attacker.
 */
public class MeleeWeapon extends Weapon {

    private final double arcRadius;
    private final double arcHalfAngleDeg;

    public MeleeWeapon(String type, int atk, double cooldownSeconds) {
        this(type, atk, cooldownSeconds,
                GameConfig.MELEE_ARC_RADIUS,
                GameConfig.MELEE_ARC_HALF_ANGLE_DEG);
    }

    public MeleeWeapon(String type, int atk, double cooldownSeconds,
                       double arcRadius, double arcHalfAngleDeg) {
        super(type, atk, cooldownSeconds);
        this.arcRadius = arcRadius;
        this.arcHalfAngleDeg = arcHalfAngleDeg;
    }

    @Override
    public Hitbox createAttackHitbox(Character attacker, double clickX, double clickY) {
        double angle = Math.atan2(clickY - attacker.getY(), clickX - attacker.getX());

        return new Hitbox(
                attacker,
                getAtk(),
                new ArcShape(arcRadius, Math.toRadians(arcHalfAngleDeg)),
                new StaticMotion(),
                new HitEachOncePolicy(),
                "melee_arc:" + getType(),
                attacker.getX(),
                attacker.getY(),
                angle,
                GameConfig.MELEE_HITBOX_LIFETIME_SECONDS,
                true);
    }
}