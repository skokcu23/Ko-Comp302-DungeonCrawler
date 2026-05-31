package UI.hitboxrenderers;

import UI.interfaces.HitboxRenderer;
import UI.registeries.SpriteRegistry;
import domain.character.Hero;
import domain.combat.Hitbox;
import domain.gameobjects.Weapon;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Renders a thrust attack (dagger, spear) as a weapon sprite that travels
 * forward then snaps back over the hitbox lifetime.
 *
 * Progress 0→0.5: weapon slides from the attacker outward (back-to-front).
 * Progress 0.5→1.0: weapon slides back inward (front-to-back).
 *
 * The sprite is drawn rotated to point along the thrust direction.
 * Falls back to a thin colored line if no sprite is available.
 */
public final class ThrustRenderer implements HitboxRenderer {

    private static final double UP_FACING_OFFSET_RAD = Math.PI / 2;

    /** Max forward distance the sprite travels from attacker center, in pixels. */
    private static final double MAX_REACH_PX = 40.0;

    private static final int SPRITE_SIZE = 28;
    private static final Color FALLBACK_COLOR = new Color(200, 200, 100, 180);

    @Override
    public void draw(Graphics2D g2, Hitbox hitbox) {
        double progress = hitbox.getProgress();
        // Ping-pong: 0→1→0 over the hitbox lifetime
        double pingPong = progress <= 0.5 ? progress * 2.0 : (1.0 - progress) * 2.0;
        double offset = pingPong * MAX_REACH_PX;

        double angle = hitbox.getAngleRad();
        double cx = hitbox.getX() + Math.cos(angle) * offset;
        double cy = hitbox.getY() + Math.sin(angle) * offset;

        BufferedImage sprite = pickSprite(hitbox);
        if (sprite != null) {
            RotatedSprite.draw(g2, sprite, cx, cy, angle + UP_FACING_OFFSET_RAD, SPRITE_SIZE);
        } else {
            drawFallback(g2, hitbox, cx, cy, angle);
        }
    }

    private void drawFallback(Graphics2D g2, Hitbox hitbox,
                               double cx, double cy, double angle) {
        int x1 = (int) hitbox.getX();
        int y1 = (int) hitbox.getY();
        int x2 = (int) cx;
        int y2 = (int) cy;
        g2.setColor(FALLBACK_COLOR);
        g2.drawLine(x1, y1, x2, y2);
    }

    private BufferedImage pickSprite(Hitbox hitbox) {
        if (hitbox.getAttacker() instanceof Hero hero) {
            Weapon equipped = hero.getEquippedWeapon();
            return equipped != null ? SpriteRegistry.spriteFor(equipped.getType()) : null;
        }
        return null;
    }
}
