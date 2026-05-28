package domain.combat.shape;

import domain.character.Character;

/**
 * A simple radius-based hit area. Use for projectiles (arrows, magic
 * bolts) where direction is irrelevant — anything within the radius
 * counts as a hit.
 */
public class CircleShape implements HitboxShape {

    private final double radius;

    public CircleShape(double radius) {
        this.radius = radius;
    }

    @Override
    public boolean overlaps(double anchorX, double anchorY, double angleRad, Character target) {
        double dx = target.getX() - anchorX;
        double dy = target.getY() - anchorY;
        return (dx * dx + dy * dy) <= (radius * radius);
    }

    public double getRadius() {
        return radius;
    }
}