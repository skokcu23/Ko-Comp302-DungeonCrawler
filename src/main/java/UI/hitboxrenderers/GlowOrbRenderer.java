package UI.hitboxrenderers;

import domain.combat.Hitbox;

import java.awt.Color;
import java.awt.Graphics2D;

import UI.interfaces.HitboxRenderer;

/**
 * Renders a glowing colored circle. Used for magical projectiles
 * (sorcerer bolts, fireballs) that don't have a sprite — the color and
 * radius define the visual.
 *
 * Adding a green poison orb? Register a new GlowOrbRenderer with green
 * + larger radius. No new class needed.
 */
public final class GlowOrbRenderer implements HitboxRenderer {

    private final Color color;
    private final int radius;

    public GlowOrbRenderer(Color color, int radius) {
        this.color = color;
        this.radius = radius;
    }

    @Override
    public void draw(Graphics2D g2, Hitbox hitbox) {
        g2.setColor(color);
        g2.fillOval((int) hitbox.getX() - radius,
                (int) hitbox.getY() - radius,
                radius * 2, radius * 2);
    }
}