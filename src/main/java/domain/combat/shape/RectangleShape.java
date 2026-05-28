package domain.combat.shape;

import domain.character.Character;

/**
 * A directed rectangle: length forward of the anchor, width
 * perpendicular. Use for thrust attacks (spear, lance) where the hit
 * area extends in a line.
 *
 * The rectangle's "long axis" points along the orientation angle; the
 * "short axis" is perpendicular.
 */
public class RectangleShape implements HitboxShape {

    private final double length;
    private final double width;

    public RectangleShape(double length, double width) {
        this.length = length;
        this.width = width;
    }

    @Override
    public boolean overlaps(double anchorX, double anchorY, double angleRad, Character target) {
        // Translate target into the shape's local frame and check
        // against an axis-aligned box.
        double dx = target.getX() - anchorX;
        double dy = target.getY() - anchorY;
        double cos = Math.cos(-angleRad);
        double sin = Math.sin(-angleRad);
        double localX = dx * cos - dy * sin;
        double localY = dx * sin + dy * cos;

        return localX >= 0 && localX <= length
                && localY >= -width / 2 && localY <= width / 2;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }
}