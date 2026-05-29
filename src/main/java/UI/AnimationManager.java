package UI;

import config.GameConfig;
import domain.character.Hero;
import domain.character.enemy.Enemy;
import domain.character.enemy.Knight;
import domain.combat.Hitbox;
import domain.combat.shape.ArcShape;
import domain.gameobjects.Weapon;
import domain.status.AttackCooldownStatus;
import domain.world.GameState;
import domain.world.World;
import domain.character.Character;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * AnimationManager centralises every time-based visual effect for the game
 * screen so that GameScreen only paints — it never mutates animation state.
 *
 * Responsibilities:
 * - Walk-cycle frame counter (shared across all characters)
 * - Melee attack slash animation (origin → direction → arc)
 * - Hit-flash overlay per enemy
 * - Floating damage number particles
 *
 */
public class AnimationManager {

    // ── Walk cycle ────────────────────────────────────────────────────────────
    private int animationFrame = 0;
    private long lastAnimationTime = System.currentTimeMillis();
    private static final int ANIM_INTERVAL_MS = 120; // ms per frame

    // ── Melee attack slash ────────────────────────────────────────────────────
    private boolean isAttacking = false;
    private long attackStartTime = 0;
    private double attackAngle = 0; // radians toward target
    private double attackOriginX = 0;
    private double attackOriginY = 0;
    private static final long ATTACK_DURATION_MS = 250;

    // ── Hit flash ────────────────────────────────────────────────────────────
    private final Map<Enemy, Long> hitFlashMap = new HashMap<>();
    private static final long HIT_FLASH_MS = 200;

    // ── Damage numbers ────────────────────────────────────────────────────────
    private static final long DAMAGE_NUMBER_LIFETIME_MS = 800;

    private final Map<Character, Integer> lastHpSnapshot = new HashMap<>();
    private long heroHurtFlashEndMs = 0;
    private static final long HERO_HURT_FLASH_DURATION_MS = 250;

    private static class DamageNumber {
        final int x;
        final int y;
        final String text;
        final long spawnTime;

        DamageNumber(int x, int y, String text) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.spawnTime = System.currentTimeMillis();
        }
    }

    private final ArrayList<DamageNumber> damageNumbers = new ArrayList<>();

    // ── Projectiles ───────────────────────────────────────────────────────────
    /** A flying projectile (arrow, magic bolt, etc.) */
    public static class Projectile {
        public double x, y;
        public final double startX, startY;
        public final double vx, vy;
        public final double angle;
        public final long spawnTime;
        public final long lifetimeMs;
        public final double maxRangePx; // stops when travelled this far
        public final BufferedImage sprite;
        public final int size;
        public boolean dead = false; // set true to kill immediately (e.g. on hit)

        public Projectile(double x, double y, double targetX, double targetY,
                double speedPxPerSec, long lifetimeMs, double maxRangePx,
                BufferedImage sprite, Color glowColor, int size) {
            this.x = x;
            this.y = y;
            this.startX = x;
            this.startY = y;
            this.spawnTime = System.currentTimeMillis();
            this.lifetimeMs = lifetimeMs;
            this.maxRangePx = maxRangePx;
            this.sprite = sprite;
            this.size = size;
            double dx = targetX - x;
            double dy = targetY - y;
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len < 1)
                len = 1;
            double spd = speedPxPerSec / 1000.0;
            this.vx = dx / len * spd;
            this.vy = dy / len * spd;
            this.angle = Math.atan2(dy, dx);
        }

        public boolean isAlive() {
            if (dead)
                return false;
            if (System.currentTimeMillis() - spawnTime >= lifetimeMs)
                return false;
            double travelled = Math.sqrt((x - startX) * (x - startX) + (y - startY) * (y - startY));
            return travelled <= maxRangePx;
        }

        public void update(long deltMs) {
            x += vx * deltMs;
            y += vy * deltMs;
        }
    }

    private final List<Projectile> projectiles = new ArrayList<>();
    private long lastProjectileUpdate = System.currentTimeMillis();

    // ─────────────────────────────────────────────────────────────────────────
    // Public API
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Must be called once at the start of every paintComponent() call.
     * Advances the walk-cycle frame and moves all live projectiles.
     */
    public void tick() {
        long now = System.currentTimeMillis();
        if (now - lastAnimationTime >= ANIM_INTERVAL_MS) {
            animationFrame = (animationFrame + 1) % 4;
            lastAnimationTime = now;
        }

        // Advance projectiles
        long deltMs = now - lastProjectileUpdate;
        lastProjectileUpdate = now;
        for (Projectile p : projectiles)
            p.update(deltMs);
        projectiles.removeIf(p -> !p.isAlive());
    }

    /** Current walk-cycle index (0-3). Use to index into sprite arrays. */
    public int getAnimationFrame() {
        return animationFrame;
    }

    // ── Attack ────────────────────────────────────────────────────────────────

    /**
     * Starts a melee slash animation from (originX, originY) aimed at (targetX,
     * targetY).
     */
    public void startAttack(double originX, double originY,
            double targetX, double targetY) {
        isAttacking = true;
        attackStartTime = System.currentTimeMillis();
        attackOriginX = originX;
        attackOriginY = originY;
        attackAngle = Math.atan2(targetY - originY, targetX - originX);
    }

    /** Returns true while the slash animation is still playing. */
    public boolean isAttacking() {
        return isAttacking && System.currentTimeMillis() - attackStartTime < ATTACK_DURATION_MS;
    }

    /**
     * Draws the sword slash arc. Call this after the hero sprite so the
     * sword renders on top of the character.
     *
     * @param g2    graphics context (transform will be restored on exit)
     * @param sword the sword BufferedImage from SpriteRegistry
     */
    public void drawAttackAnimation(Graphics2D g2, BufferedImage weaponSprite) {
        if (!isAttacking()) {
            isAttacking = false;
            return;
        }

        long age = System.currentTimeMillis() - attackStartTime;
        float progress = (float) age / ATTACK_DURATION_MS; // 0→1
        float alpha = 1.0f - progress; // fades out

        double reach = GameConfig.TILE_SIZE * 1.4;
        int tipX = (int) (attackOriginX + Math.cos(attackAngle) * reach);
        int tipY = (int) (attackOriginY + Math.sin(attackAngle) * reach);

        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Slash line
        g2.setColor(new Color(255, 255, 200));
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine((int) attackOriginX, (int) attackOriginY, tipX, tipY);
        g2.setStroke(new BasicStroke(1f));

        // Weapon sprite at the tip, rotated along the attack angle
        if (weaponSprite != null) {
            int sz = 24;
            AffineTransform saved = g2.getTransform();
            g2.translate(tipX, tipY);
            g2.rotate(attackAngle + Math.PI / 4); // 45° so blade points outward
            g2.drawImage(weaponSprite, -sz / 2, -sz / 2, sz, sz, null);
            g2.setTransform(saved);
        }

        g2.setComposite(prev);
    }

    // ── Hit flash ────────────────────────────────────────────────────────────

    /**
     * Records that an enemy was just hit. The flash will render for HIT_FLASH_MS.
     */
    public void registerHit(Enemy enemy) {
        hitFlashMap.put(enemy, System.currentTimeMillis());
    }

    /**
     * Returns true if this enemy should currently render with a red flash overlay.
     */
    public boolean isFlashing(Enemy enemy) {
        Long t = hitFlashMap.get(enemy);
        return t != null && System.currentTimeMillis() - t < HIT_FLASH_MS;
    }

    /**
     * Draws a semi-transparent red rectangle over the given pixel bounds
     * if the enemy is currently flashing. Safe to call unconditionally.
     */
    public void drawHitFlash(Graphics2D g2, Enemy enemy, int px, int py) {
        if (!isFlashing(enemy))
            return;
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        g2.setColor(new Color(255, 0, 0));
        g2.fillRect(px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        g2.setComposite(prev);
    }

    // ── Damage numbers ────────────────────────────────────────────────────────

    /**
     * Spawns a floating damage number at screen pixel (x, y).
     *
     * @param x    centre-x of the target (not adjusted — caller can offset)
     * @param y    top of the target (number floats upward from here)
     * @param text e.g. "-5"
     */
    public void spawnDamageNumber(int x, int y, String text) {
        damageNumbers.add(new DamageNumber(x, y, text));
    }

    /**
     * Draws all live damage numbers and removes expired ones.
     * Call this last so numbers render above everything else.
     */
    public void drawDamageNumbers(Graphics2D g2) {
        long now = System.currentTimeMillis();
        Font font = new Font("Monospaced", Font.BOLD, 14);
        g2.setFont(font);

        Iterator<DamageNumber> it = damageNumbers.iterator();
        while (it.hasNext()) {
            DamageNumber dn = it.next();
            long age = now - dn.spawnTime;
            if (age > DAMAGE_NUMBER_LIFETIME_MS) {
                it.remove();
                continue;
            }

            float alpha = 1.0f - (age / (float) DAMAGE_NUMBER_LIFETIME_MS);
            int floatY = dn.y - (int) (age / 20.0); // float upward

            Composite prev = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(255, 80, 80));
            g2.drawString(dn.text, dn.x, floatY);
            g2.setComposite(prev);
        }
    }

    // ── Projectile public API ─────────────────────────────────────────────────

    /**
     * Fires a new projectile from (originX, originY) toward (targetX, targetY).
     *
     * @param speedPxPerSec pixels per second
     * @param lifetimeMs    how long the projectile lives (automatically despawns)
     * @param sprite        image to draw (can be null — uses glowColor as fallback)
     * @param glowColor     coloured circle drawn behind the sprite for magic/glow
     * @param size          pixel size to render the sprite
     */
    /**
     * @param maxRangePx projectile is killed when it has travelled this many pixels
     */
    public void spawnProjectile(double originX, double originY,
            double targetX, double targetY,
            double speedPxPerSec, long lifetimeMs, double maxRangePx,
            BufferedImage sprite, Color glowColor, int size) {
        projectiles.add(new Projectile(originX, originY, targetX, targetY,
                speedPxPerSec, lifetimeMs, maxRangePx, sprite, glowColor, size));
    }

    /**
     * Kills all projectiles that are within hitRadiusPx of (x, y). Call after
     * dealing damage.
     */
    public void killProjectilesNear(double x, double y, double hitRadiusPx) {
        for (Projectile p : projectiles) {
            double dx = p.x - x;
            double dy = p.y - y;
            if (dx * dx + dy * dy <= hitRadiusPx * hitRadiusPx) {
                p.dead = true;
            }
        }
    }

    /**
     * Returns a snapshot of live projectiles (for collision detection in
     * GameManager).
     */
    public List<Projectile> getProjectiles() {
        return projectiles;
    }

    /**
     * Draws all live projectiles. Call between world objects and HUD so
     * projectiles appear above characters.
     */
    public void drawProjectiles(Graphics2D g2) {
        for (Projectile p : projectiles) {
            AffineTransform saved = g2.getTransform();

            int half = p.size / 2;
            g2.translate((int) p.x, (int) p.y);
            g2.rotate(p.angle);

            // Sprite only — no glow
            if (p.sprite != null) {
                g2.drawImage(p.sprite, -half, -half, p.size, p.size, null);
            } else {
                // Fallback: blue dot
                g2.setColor(new Color(60, 100, 255));
                g2.fillOval(-half, -half, p.size, p.size);
            }

            g2.setTransform(saved);
        }
    }

    public void observeHpChanges(GameState state) {
        Hero hero = state.getHero();
        if (hero != null) {
            int currentHp = hero.getStats().getHp();
            Integer prev = lastHpSnapshot.get(hero);
            if (prev != null && currentHp < prev) {
                int damage = prev - currentHp;
                spawnDamageNumber(
                        (int) hero.getX(),
                        (int) hero.getY() - GameConfig.TILE_SIZE / 2,
                        "-" + damage);
                heroHurtFlashEndMs = System.currentTimeMillis() + HERO_HURT_FLASH_DURATION_MS;
            }
            lastHpSnapshot.put(hero, currentHp);
        }

        for (Enemy enemy : state.getEnemies()) {
            int currentHp = enemy.getStats().getHp();
            Integer prev = lastHpSnapshot.get(enemy);
            if (prev != null && currentHp < prev) {
                int damage = prev - currentHp;
                registerHit(enemy);
                spawnDamageNumber(
                        (int) enemy.getX(),
                        (int) enemy.getY() - GameConfig.TILE_SIZE / 2,
                        "-" + damage);
            }
            lastHpSnapshot.put(enemy, currentHp);
        }

        lastHpSnapshot.keySet().removeIf(c -> c != hero && !state.getEnemies().contains(c));
    }

    /**
     * Renders every hitbox in the world as its visual representation.
     * Sprite selection is keyed on the hitbox's "kind" string.
     */
    public void drawHitboxes(Graphics2D g2, GameState state) {
        for (Hitbox h : state.getHitboxes()) {
            drawHitbox(g2, h);
        }
    }

    private void drawHitbox(Graphics2D g2, Hitbox h) {
        String kind = h.getKind();

        if (kind.equals("projectile:sorcerer")) {
            // Blue dot for sorcerer magic bolt
            int r = 7;
            g2.setColor(new Color(60, 100, 255));
            g2.fillOval((int) h.getX() - r, (int) h.getY() - r, r * 2, r * 2);
        } else if (kind.startsWith("projectile:")) {
            // Draw the arrow sprite oriented toward its motion direction.
            BufferedImage sprite = getProjectileSprite(kind);
            if (sprite != null) {
                drawRotatedSprite(g2, sprite, h.getX(), h.getY(), h.getAngleRad(), 24);
            } else {
                g2.setColor(Color.YELLOW);
                g2.fillOval((int) h.getX() - 4, (int) h.getY() - 4, 8, 8);
            }
        } else if (kind.startsWith("melee_arc:") || kind.equals("knight_swing") || kind.equals("unarmed")) {
            // Draw a fading translucent arc to convey the swing.
            drawArcEffect(g2, h);
        }
        // Other kinds — extend here for new weapon types.
    }

    private void drawArcEffect(Graphics2D g2, Hitbox h) {
        if (!(h.getShape() instanceof ArcShape arc))
            return;

        BufferedImage sprite = getMeleeWeaponSprite(h);
        if (sprite == null) {
            // No sprite available — fall back to thin colored arc so combat
            // is still readable. Better than rendering nothing.
            g2.setColor(new Color(255, 230, 100, 80));
            int diameter = (int) (arc.getRadius() * 2);
            int x = (int) (h.getX() - arc.getRadius());
            int y = (int) (h.getY() - arc.getRadius());
            int startDeg = (int) Math.toDegrees(-h.getAngleRad() - arc.getHalfAngleRad());
            int extentDeg = (int) Math.toDegrees(arc.getHalfAngleRad() * 2);
            g2.fillArc(x, y, diameter, diameter, startDeg, extentDeg);
            return;
        }

        // Sword sprite swings from -halfAngle to +halfAngle of the base angle
        // over the hitbox's lifetime.
        double progress = h.getProgress(); // 0.0 → 1.0
        double startOffset = -arc.getHalfAngleRad();
        double endOffset = arc.getHalfAngleRad();
        double currentOffset = startOffset + (endOffset - startOffset) * progress;
        double swingAngle = h.getAngleRad() + currentOffset;

        // Distance from the pivot (attacker) to where the sword's center
        // should sit. Roughly the middle of the arc reach.
        double pivotDistance = arc.getRadius() * 0.55;

        double centerX = h.getX() + Math.cos(swingAngle) * pivotDistance;
        double centerY = h.getY() + Math.sin(swingAngle) * pivotDistance;

        // The sword sprite's natural orientation is "pointing up." We want
        // it pointing in the swing direction, so rotate by swingAngle + 90°.
        // (If the sprite's natural direction differs, adjust this offset.)
        double renderAngle = swingAngle + Math.PI / 2;

        int spriteSize = (int) (arc.getRadius() * 0.9);

        AffineTransform old = g2.getTransform();
        g2.translate(centerX, centerY);
        g2.rotate(renderAngle);
        g2.drawImage(sprite, -spriteSize / 2, -spriteSize / 2, spriteSize, spriteSize, null);
        g2.setTransform(old);
    }

    /**
     * Returns the sprite to render for a melee hitbox. Reads the attacker's
     * equipped weapon if it's a hero; otherwise uses a default sword sprite.
     */
    private BufferedImage getMeleeWeaponSprite(Hitbox h) {
        Character attacker = h.getAttacker();
        if (attacker instanceof Hero hero) {
            Weapon equipped = hero.getEquippedWeapon();
            if (equipped != null) {
                return SpriteRegistry.weaponSprite(equipped.getType());
            }
            return null; // unarmed: no sprite to render
        }
        if (attacker instanceof Knight) {
            return SpriteRegistry.SWORD_FANCY;
        }
        // Other non-hero attackers (e.g. future Sorcerer melee) — fallback.
        return SpriteRegistry.SWORD;
    }

    private BufferedImage getProjectileSprite(String kind) {
        // kind format: "projectile:bow"
        String weaponType = kind.substring("projectile:".length());
        switch (weaponType) {
            case "bow":
                return SpriteRegistry.ARROW;
            default:
                return null;
        }
    }

    private void drawRotatedSprite(Graphics2D g2, BufferedImage sprite,
            double x, double y, double angleRad, int size) {
        AffineTransform old = g2.getTransform();
        g2.translate(x, y);
        g2.rotate(angleRad);
        g2.drawImage(sprite, -size / 2, -size / 2, size, size, null);
        g2.setTransform(old);
    }

    /**
     * Draws a red overlay across the screen when the hero recently took
     * damage. Fades out over HERO_HURT_FLASH_DURATION_MS.
     */
    public void drawHeroHurtFlash(Graphics2D g2, int screenWidth, int screenHeight) {
        long now = System.currentTimeMillis();
        if (now >= heroHurtFlashEndMs)
            return;

        long remaining = heroHurtFlashEndMs - now;
        float intensity = remaining / (float) HERO_HURT_FLASH_DURATION_MS;
        int alpha = (int) (100 * intensity);

        g2.setColor(new Color(200, 0, 0, alpha));
        g2.fillRect(0, 0, screenWidth, screenHeight);
    }

    public void drawAttackCooldownIndicator(Graphics2D g2, Hero hero) {
        AttackCooldownStatus cooldown = hero.getStatusContainer()
                .getStatus(AttackCooldownStatus.class)
                .orElse(null);
        if (cooldown == null)
            return;

        // Draw a small arc below the hero showing remaining cooldown.
        double progress = cooldown.getProgress(); // 0.0 (just started) to 1.0 (ready)
        int size = 18;
        int x = (int) hero.getX() - size / 2;
        int y = (int) hero.getY() + GameConfig.TILE_SIZE / 2 + 2;

        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillOval(x, y, size, size);

        g2.setColor(new Color(255, 200, 80, 220));
        g2.fillArc(x + 2, y + 2, size - 4, size - 4, 90, -(int) (360 * progress));
    }
}
