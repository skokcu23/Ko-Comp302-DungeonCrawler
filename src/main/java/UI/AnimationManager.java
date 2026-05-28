package UI;

import config.GameConfig;
import domain.character.enemy.Enemy;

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
 *  - Walk-cycle frame counter (shared across all characters)
 *  - Melee attack slash animation (origin → direction → arc)
 *  - Hit-flash overlay per enemy
 *  - Floating damage number particles
 *
*/
public class AnimationManager {

    // ── Walk cycle ────────────────────────────────────────────────────────────
    private int  animationFrame    = 0;
    private long lastAnimationTime = System.currentTimeMillis();
    private static final int ANIM_INTERVAL_MS = 120; // ms per frame

    // ── Melee attack slash ────────────────────────────────────────────────────
    private boolean isAttacking          = false;
    private long    attackStartTime      = 0;
    private double  attackAngle          = 0;          // radians toward target
    private double  attackOriginX        = 0;
    private double  attackOriginY        = 0;
    private static final long ATTACK_DURATION_MS = 250;

    // ── Hit flash ────────────────────────────────────────────────────────────
    private final Map<Enemy, Long> hitFlashMap    = new HashMap<>();
    private static final long HIT_FLASH_MS        = 200;

    // ── Damage numbers ────────────────────────────────────────────────────────
    private static final long  DAMAGE_NUMBER_LIFETIME_MS = 800;

    private static class DamageNumber {
        final int    x;
        final int    y;
        final String text;
        final long   spawnTime;

        DamageNumber(int x, int y, String text) {
            this.x         = x;
            this.y         = y;
            this.text      = text;
            this.spawnTime = System.currentTimeMillis();
        }
    }

    private final ArrayList<DamageNumber> damageNumbers = new ArrayList<>();

    // ── Projectiles ───────────────────────────────────────────────────────────
    /** A flying projectile (arrow, magic bolt, etc.) */
    public static class Projectile {
        public double x, y;
        public final double vx, vy;         // pixels/ms
        public final double angle;          // radians
        public final long   spawnTime;
        public final long   lifetimeMs;
        public final BufferedImage sprite;
        public final Color  glowColor;      // tint drawn behind sprite
        public final int    size;

        public Projectile(double x, double y, double targetX, double targetY,
                          double speedPxPerSec, long lifetimeMs,
                          BufferedImage sprite, Color glowColor, int size) {
            this.x          = x;
            this.y          = y;
            this.spawnTime  = System.currentTimeMillis();
            this.lifetimeMs = lifetimeMs;
            this.sprite     = sprite;
            this.glowColor  = glowColor;
            this.size       = size;
            double dx = targetX - x;
            double dy = targetY - y;
            double len = Math.sqrt(dx * dx + dy * dy);
            if (len < 1) len = 1;
            double spd = speedPxPerSec / 1000.0; // px/ms
            this.vx    = dx / len * spd;
            this.vy    = dy / len * spd;
            this.angle = Math.atan2(dy, dx);
        }

        public boolean isAlive() {
            return System.currentTimeMillis() - spawnTime < lifetimeMs;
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
            animationFrame    = (animationFrame + 1) % 4;
            lastAnimationTime = now;
        }

        // Advance projectiles
        long deltMs = now - lastProjectileUpdate;
        lastProjectileUpdate = now;
        projectiles.removeIf(p -> !p.isAlive());
        for (Projectile p : projectiles) p.update(deltMs);
    }

    /** Current walk-cycle index (0-3). Use to index into sprite arrays. */
    public int getAnimationFrame() {
        return animationFrame;
    }

    // ── Attack ────────────────────────────────────────────────────────────────

    /**
     * Starts a melee slash animation from (originX, originY) aimed at (targetX, targetY).
     */
    public void startAttack(double originX, double originY,
                            double targetX, double targetY) {
        isAttacking     = true;
        attackStartTime = System.currentTimeMillis();
        attackOriginX   = originX;
        attackOriginY   = originY;
        attackAngle     = Math.atan2(targetY - originY, targetX - originX);
    }

    /** Returns true while the slash animation is still playing. */
    public boolean isAttacking() {
        return isAttacking && System.currentTimeMillis() - attackStartTime < ATTACK_DURATION_MS;
    }

    /**
     * Draws the sword slash arc. Call this after the hero sprite so the
     * sword renders on top of the character.
     *
     * @param g2     graphics context (transform will be restored on exit)
     * @param sword  the sword BufferedImage from SpriteRegistry
     */
    public void drawAttackAnimation(Graphics2D g2, BufferedImage sword) {
        if (sword == null || !isAttacking()) {
            isAttacking = false;
            return;
        }

        long   age      = System.currentTimeMillis() - attackStartTime;
        double progress = (double) age / ATTACK_DURATION_MS;

        // Ease-in-out: slow start → fast middle → slow end
        double eased = progress < 0.5
                ? 2 * progress * progress
                : 1 - Math.pow(-2 * progress + 2, 2) / 2;

        double reach = GameConfig.TILE_SIZE * 1.2;
        int    wx    = (int) (attackOriginX + Math.cos(attackAngle) * reach);
        int    wy    = (int) (attackOriginY + Math.sin(attackAngle) * reach);

        // Arc trail — 5 ghost copies fading in behind the blade
        for (int t = 5; t >= 1; t--) {
            double pastEased = Math.max(0, eased - t * 0.08);
            double pastAngle = attackAngle + (-Math.PI / 2 + pastEased * Math.PI);
            float  alpha     = (5 - t) / 12.0f;

            Composite   prevComp = g2.getComposite();
            AffineTransform prev = g2.getTransform();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.translate(wx, wy);
            g2.rotate(pastAngle + Math.PI / 4);
            g2.drawImage(sword, -12, -12, 48, 48, null);
            g2.setTransform(prev);
            g2.setComposite(prevComp);
        }

        // Main blade — grows then shrinks for a "impact" pulse
        double slashAngle = attackAngle + (-Math.PI / 2 + eased * Math.PI);
        int    size       = (int) (20 + 10 * Math.sin(eased * Math.PI));

        AffineTransform old = g2.getTransform();
        g2.translate(wx, wy);
        g2.rotate(slashAngle + Math.PI / 4);
        g2.drawImage(sword, -size / 2, -size / 2, size, size, null);
        g2.setTransform(old);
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
        if (!isFlashing(enemy)) return;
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
        long now  = System.currentTimeMillis();
        Font font = new Font("Monospaced", Font.BOLD, 14);
        g2.setFont(font);

        Iterator<DamageNumber> it = damageNumbers.iterator();
        while (it.hasNext()) {
            DamageNumber dn  = it.next();
            long         age = now - dn.spawnTime;
            if (age > DAMAGE_NUMBER_LIFETIME_MS) { it.remove(); continue; }

            float alpha  = 1.0f - (age / (float) DAMAGE_NUMBER_LIFETIME_MS);
            int   floatY = dn.y - (int) (age / 20.0); // float upward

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
    public void spawnProjectile(double originX, double originY,
                                double targetX, double targetY,
                                double speedPxPerSec, long lifetimeMs,
                                BufferedImage sprite, Color glowColor, int size) {
        projectiles.add(new Projectile(originX, originY, targetX, targetY,
                                       speedPxPerSec, lifetimeMs, sprite, glowColor, size));
    }

    /** Returns a snapshot of live projectiles (for collision detection in GameManager). */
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

            // Glow halo behind the sprite
            if (p.glowColor != null) {
                Composite prev = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
                g2.setColor(p.glowColor);
                g2.fillOval(-half - 4, -half - 4, p.size + 8, p.size + 8);
                g2.setComposite(prev);
            }

            // Sprite or coloured dot fallback
            if (p.sprite != null) {
                g2.drawImage(p.sprite, -half, -half, p.size, p.size, null);
            } else if (p.glowColor != null) {
                g2.setColor(p.glowColor);
                g2.fillOval(-half / 2, -half / 2, half, half);
            }

            g2.setTransform(saved);
        }
    }
}
