package UI.hitboxrenderers;

import UI.interfaces.HitboxRenderer;
import UI.registeries.SpriteRegistry;
import domain.character.Character;
import domain.character.Hero;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;
import domain.combat.shape.ArcShape;
import domain.gameobjects.Weapon;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * Renders a melee swing as a weapon sprite tracing through the arc over
 * the hitbox's lifetime. If the attacker has no sprite-bearing weapon
 * (unarmed hero, sorcerer melee), falls back to a translucent arc so
 * combat is still readable.
 *
 * Stateless — sprite is read from the hitbox's attacker every draw.
 */
public final class SwingingMeleeRenderer implements HitboxRenderer {

    /** Fraction of arc radius where the swinging sword's center sits. */
    private static final double PIVOT_RATIO = 0.55;

    /** Sword sprite size as a fraction of arc radius. */
    private static final double SPRITE_RATIO = 0.9;

    /**
     * Pixel-art weapons are drawn pointing up. Math.atan2 gives angles
     * relative to the positive X axis ("right is zero"). Adding +PI/2
     * to the angle aligns an up-facing sprite with the motion direction.
     */
    private static final double UP_FACING_OFFSET_RAD = Math.PI / 2;

    private static final Color FALLBACK_ARC_COLOR = new Color(255, 230, 100, 80);

    @Override
    public void draw(Graphics2D g2, Hitbox hitbox) {
        if (!(hitbox.getShape() instanceof ArcShape arc))
            return;

        BufferedImage sprite = pickWeaponSprite(hitbox);
        if (sprite == null) {
            drawArcFallback(g2, hitbox, arc);
        } else {
            drawSwingingSprite(g2, hitbox, arc, sprite);
        }
    }

    private void drawSwingingSprite(Graphics2D g2, Hitbox hitbox,
            ArcShape arc, BufferedImage sprite) {
        double progress = hitbox.getProgress();
        double swingOffset = -arc.getHalfAngleRad()
                + (2 * arc.getHalfAngleRad()) * progress;
        double swingAngle = hitbox.getAngleRad() + swingOffset;

        double pivotDistance = arc.getRadius() * PIVOT_RATIO;
        double centerX = hitbox.getX() + Math.cos(swingAngle) * pivotDistance;
        double centerY = hitbox.getY() + Math.sin(swingAngle) * pivotDistance;
        double renderAngle = swingAngle + UP_FACING_OFFSET_RAD;
        int spriteSize = (int) (arc.getRadius() * SPRITE_RATIO);

        RotatedSprite.draw(g2, sprite, centerX, centerY, renderAngle, spriteSize);
    }

    private void drawArcFallback(Graphics2D g2, Hitbox hitbox, ArcShape arc) {
        int diameter = (int) (arc.getRadius() * 2);
        int x = (int) (hitbox.getX() - arc.getRadius());
        int y = (int) (hitbox.getY() - arc.getRadius());
        int startDeg = (int) Math.toDegrees(-hitbox.getAngleRad() - arc.getHalfAngleRad());
        int extentDeg = (int) Math.toDegrees(arc.getHalfAngleRad() * 2);

        g2.setColor(FALLBACK_ARC_COLOR);
        g2.fillArc(x, y, diameter, diameter, startDeg, extentDeg);
    }

    /**
     * Hero's swing uses their equipped weapon. Enemy's swing uses their
     * type's signature weapon from SpriteRegistry. Unknown attackers
     * fall back to the default sword. Unarmed hero returns null so the
     * arc fallback kicks in.
     */
    private BufferedImage pickWeaponSprite(Hitbox hitbox) {
        Character attacker = hitbox.getAttacker();
        if (attacker instanceof Hero hero) {
            Weapon equipped = hero.getEquippedWeapon();
            return equipped != null ? SpriteRegistry.spriteFor(equipped.getType()) : null;
        }
        if (attacker instanceof Enemy enemy) {
            return SpriteRegistry.enemyWeaponSprite(enemy.getType());
        }
        return SpriteRegistry.SWORD;
    }
}