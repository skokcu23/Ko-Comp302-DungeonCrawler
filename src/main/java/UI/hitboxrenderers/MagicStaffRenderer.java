package UI.hitboxrenderers;

import UI.interfaces.HitboxRenderer;
import domain.combat.Hitbox;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;

/**
 * Renders the magic staff projectile as a purple glowing orb with a
 * fading particle trail behind it.
 *
 * The trail consists of 4 dots placed behind the orb along the reverse
 * of the travel direction, each smaller and more transparent than the
 * previous one.
 */
public final class MagicStaffRenderer implements HitboxRenderer {

    private static final Color ORB_COLOR = new Color(160, 60, 255);
    private static final int ORB_RADIUS = 8;

    private static final int TRAIL_DOTS = 4;
    private static final double TRAIL_SPACING_PX = 10.0;
    private static final float TRAIL_ALPHA_START = 0.55f;

    @Override
    public void draw(Graphics2D g2, Hitbox hitbox) {
        double angle = hitbox.getAngleRad();
        double x = hitbox.getX();
        double y = hitbox.getY();

        // Reverse direction for trail
        double trailDx = -Math.cos(angle);
        double trailDy = -Math.sin(angle);

        // Draw trail dots first (behind the orb)
        Composite saved = g2.getComposite();
        for (int i = 1; i <= TRAIL_DOTS; i++) {
            float alpha = TRAIL_ALPHA_START * (1.0f - (float) i / (TRAIL_DOTS + 1));
            int radius = Math.max(2, ORB_RADIUS - i * 2);
            double tx = x + trailDx * TRAIL_SPACING_PX * i;
            double ty = y + trailDy * TRAIL_SPACING_PX * i;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(ORB_COLOR);
            g2.fillOval((int) tx - radius, (int) ty - radius, radius * 2, radius * 2);
        }
        g2.setComposite(saved);

        // Draw main orb on top
        g2.setColor(ORB_COLOR);
        g2.fillOval((int) x - ORB_RADIUS, (int) y - ORB_RADIUS,
                ORB_RADIUS * 2, ORB_RADIUS * 2);
    }
}
