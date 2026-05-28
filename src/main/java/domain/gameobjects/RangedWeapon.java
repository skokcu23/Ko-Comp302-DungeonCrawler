package domain.gameobjects;

import config.GameConfig;
import domain.character.Character;
import domain.combat.Hitbox;
import domain.combat.motion.LinearMotion;
import domain.combat.policy.SingleHitPolicy;
import domain.combat.shape.CircleShape;

/**
 * Ranged weapons fire a projectile from the attacker in the click
 * direction. The projectile is a small circle moving at fixed speed,
 * dies on first hit or at max range.
 *
 * Replaces the previous "bow as MeleeWeapon" hack.
 */
public class RangedWeapon extends Weapon {

    private final double projectileSpeed;
    private final double maxRangePx;

    public RangedWeapon(String type, int atk, double cooldownSeconds,
            double projectileSpeed, double maxRangePx) {
        super(type, atk, cooldownSeconds);
        this.projectileSpeed = projectileSpeed;
        this.maxRangePx = maxRangePx;
    }

    @Override
    public Hitbox createAttackHitbox(Character attacker, double clickX, double clickY) {
        double angle = Math.atan2(clickY - attacker.getY(), clickX - attacker.getX());
        double lifetime = maxRangePx / projectileSpeed;

        return new Hitbox(
                attacker,
                getAtk(),
                new CircleShape(GameConfig.PROJECTILE_HIT_RADIUS),
                new LinearMotion(angle, projectileSpeed),
                new SingleHitPolicy(),
                "projectile:" + getType(),
                attacker.getX(),
                attacker.getY(),
                angle,
                lifetime);
    }

    public double getProjectileSpeed() {
        return projectileSpeed;
    }

    public double getMaxRangePx() {
        return maxRangePx;
    }
}