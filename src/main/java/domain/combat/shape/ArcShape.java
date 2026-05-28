package domain.combat.shape;

import domain.character.Character;

/**
 * A wedge-shaped hit area: a sector of a circle. Defined by a radius
 * and a half-angle. The shape is oriented by the hitbox's angle; a
 * target is inside if it's within the radius AND within ±halfAngle of
 * the orientation direction.
 *
 * Use for melee swings: the sword sweeps in front of the attacker,
 * covering a range of angles within reach.
 */
public class ArcShape implements HitboxShape {

    private final double radius;
    private final double halfAngleRad;

    public ArcShape(double radius, double halfAngleRad) {
        this.radius = radius;
        this.halfAngleRad = halfAngleRad;
    }

    @Override
    public boolean overlaps(double anchorX, double anchorY, double angleRad, Character target) {
        double dx = target.getX() - anchorX;
        double dy = target.getY() - anchorY;
        double distSq = dx * dx + dy * dy;
        if (distSq > radius * radius)
            return false;

        double angleToTarget = Math.atan2(dy, dx);
        double diff = Math.abs(normalizeAngle(angleToTarget - angleRad));
        return diff <= halfAngleRad;
    }

    /** Returns angle in range (-PI, PI]. */
    private double normalizeAngle(double a) {
        while (a > Math.PI)
            a -= 2 * Math.PI;
        while (a <= -Math.PI)
            a += 2 * Math.PI;
        return a;
    }

    public double getRadius() {
        return radius;
    }

    public double getHalfAngleRad() {
        return halfAngleRad;
    }
}