package UI.hitboxrenderers;

import UI.interfaces.HitboxRenderer;
import UI.registeries.SpriteRegistry;
import domain.combat.Hitbox;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Renders a sprite-based projectile (arrow, throwing knife, etc.) at its
 * hitbox position, rotated to point along its motion direction.
 *
 * The sprite and size are passed at construction so the same renderer
 * class works for any sprite-based projectile. Adding a "crossbow bolt"
 * is one line: register a new ProjectileRenderer with the bolt sprite
 * under the appropriate kind string.
 */
public final class ProjectileRenderer implements HitboxRenderer {

    /**
     * Pixel-art projectile sprites are drawn pointing up. See
     * SwingingMeleeRenderer for the explanation of this offset.
     */
    private static final double UP_FACING_OFFSET_RAD = Math.PI / 2;

    private static final Color FALLBACK_COLOR = Color.YELLOW;
    private static final int FALLBACK_RADIUS = 4;

    private final BufferedImage sprite;
    private final int renderSize;

    /**
     * @param sprite     the projectile image (e.g. SpriteRegistry.ARROW)
     * @param renderSize pixel size to draw the sprite at
     */
    public ProjectileRenderer(BufferedImage sprite, int renderSize) {
        this.sprite = sprite;
        this.renderSize = renderSize;
    }

    @Override
    public void draw(Graphics2D g2, Hitbox hitbox) {
        if (sprite == null) {
            drawFallback(g2, hitbox);
            return;
        }
        double angle = hitbox.getAngleRad() + UP_FACING_OFFSET_RAD;
        RotatedSprite.draw(g2, sprite, hitbox.getX(), hitbox.getY(),
                angle, renderSize);
    }

    private void drawFallback(Graphics2D g2, Hitbox hitbox) {
        g2.setColor(FALLBACK_COLOR);
        g2.fillOval((int) hitbox.getX() - FALLBACK_RADIUS,
                (int) hitbox.getY() - FALLBACK_RADIUS,
                FALLBACK_RADIUS * 2, FALLBACK_RADIUS * 2);
    }
}