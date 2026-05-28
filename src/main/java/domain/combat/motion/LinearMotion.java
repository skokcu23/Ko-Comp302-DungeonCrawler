package domain.combat.motion;

import domain.combat.Hitbox;

/**
 * Constant-velocity motion in a fixed direction. Use for projectiles
 * (arrows, magic bolts) that fly in a straight line at fixed speed.
 *
 * Direction is fixed at construction; speed in pixels per second.
 */
public class LinearMotion implements HitboxMotion {

    private final double velX;
    private final double velY;

    public LinearMotion(double angleRad, double speed) {
        this.velX = Math.cos(angleRad) * speed;
        this.velY = Math.sin(angleRad) * speed;
    }

    @Override
    public void tick(double deltaTime, Hitbox hitbox) {
        hitbox.setX(hitbox.getX() + velX * deltaTime);
        hitbox.setY(hitbox.getY() + velY * deltaTime);
    }
}