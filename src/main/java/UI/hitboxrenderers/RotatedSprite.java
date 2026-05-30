package UI.hitboxrenderers;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * Small utility shared by hitbox renderers. Draws a sprite rotated
 * around its center at a given world position, restoring the graphics
 * transform afterward.
 *
 * Lives here rather than on a base class because the renderers don't
 * share enough behavior to warrant inheritance — a static helper keeps
 * them independent.
 */
final class RotatedSprite {

    static void draw(Graphics2D g2, BufferedImage sprite,
            double x, double y, double angleRad, int size) {
        AffineTransform saved = g2.getTransform();
        try {
            g2.translate(x, y);
            g2.rotate(angleRad);
            g2.drawImage(sprite, -size / 2, -size / 2, size, size, null);
        } finally {
            g2.setTransform(saved);
        }
    }

    private RotatedSprite() {
    }
}