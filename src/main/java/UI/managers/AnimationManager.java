package UI.managers;

import config.GameConfig;
import domain.character.Character;
import domain.character.Hero;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;
import domain.status.AttackCooldownStatus;
import domain.world.GameState;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import UI.registeries.HitboxRendererRegistry;

/**
 * Time-based visual effects for the play screen.
 *
 * Responsibilities:
 * - Walk-cycle frame counter shared across all characters
 * - Observing HP changes to trigger hit flashes / damage numbers /
 * hero hurt overlay
 * - Hero attack cooldown indicator
 * - Hitbox rendering — delegated entirely to HitboxRendererRegistry
 *
 * What's not here:
 * - Sprite selection by type: SpriteRegistry
 * - Per-hitbox rendering logic: individual HitboxRenderer
 * implementations under UI.renderers
 * - Damage calculation: combat system; this class only observes
 *
 * Extension points:
 * - New visual feedback for HP-related events: add a spawn method
 * and a draw method, wire them through observeHpChanges and
 * renderOverlays respectively.
 * - New hitbox visual: register a HitboxRenderer with
 * HitboxRendererRegistry. Don't touch this file.
 */
public class AnimationManager {

    // ─── Tuning constants ─────────────────────────────────────────────────

    private static final int WALK_CYCLE_INTERVAL_MS = 120;
    private static final long HIT_FLASH_MS = 200;
    private static final long DAMAGE_NUMBER_LIFETIME_MS = 800;
    private static final double DAMAGE_NUMBER_RISE_PX_PER_MS = 1.0 / 20.0;
    private static final long HERO_HURT_FLASH_DURATION_MS = 250;
    private static final int HERO_HURT_FLASH_MAX_ALPHA = 100;
    private static final int COOLDOWN_INDICATOR_SIZE = 18;

    private static final Color DAMAGE_NUMBER_COLOR = new Color(255, 80, 80);
    private static final Color HIT_FLASH_COLOR = new Color(255, 0, 0);
    private static final Color HERO_HURT_COLOR = new Color(200, 0, 0);
    private static final Color COOLDOWN_BG_COLOR = new Color(0, 0, 0, 140);
    private static final Color COOLDOWN_FILL_COLOR = new Color(255, 200, 80, 220);

    // ─── State ────────────────────────────────────────────────────────────

    private int animationFrame = 0;
    private long lastAnimationTime = System.currentTimeMillis();

    private final Map<Enemy, Long> hitFlashes = new HashMap<>();
    private final List<DamageNumber> damageNumbers = new ArrayList<>();
    private final Map<Character, Integer> lastHpSnapshot = new HashMap<>();
    private long heroHurtFlashEndMs = 0;

    // ═══════════════════════════════════════════════════════════════════════
    // Walk cycle
    // ═══════════════════════════════════════════════════════════════════════

    public void tick() {
        long now = System.currentTimeMillis();
        if (now - lastAnimationTime >= WALK_CYCLE_INTERVAL_MS) {
            animationFrame = (animationFrame + 1) % 4;
            lastAnimationTime = now;
        }
    }

    public int getAnimationFrame() {
        return animationFrame;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // HP observation
    // ═══════════════════════════════════════════════════════════════════════

    public void observeHpChanges(GameState state) {
        observeHero(state.getHero());
        observeEnemies(state.getEnemies());
        pruneStaleSnapshots(state);
    }

    private void observeHero(Hero hero) {
        if (hero == null)
            return;
        int currentHp = hero.getStats().getHp();
        Integer prevHp = lastHpSnapshot.get(hero);
        if (prevHp != null && currentHp < prevHp) {
            int damage = prevHp - currentHp;
            spawnDamageNumber(
                    (int) hero.getX(),
                    (int) hero.getY() - GameConfig.TILE_SIZE / 2,
                    "-" + damage);
            heroHurtFlashEndMs = System.currentTimeMillis() + HERO_HURT_FLASH_DURATION_MS;
        }
        lastHpSnapshot.put(hero, currentHp);
    }

    private void observeEnemies(List<Enemy> enemies) {
        if (enemies == null)
            return;
        for (Enemy enemy : enemies) {
            int currentHp = enemy.getStats().getHp();
            Integer prevHp = lastHpSnapshot.get(enemy);
            if (prevHp != null && currentHp < prevHp) {
                int damage = prevHp - currentHp;
                registerHit(enemy);
                spawnDamageNumber(
                        (int) enemy.getX(),
                        (int) enemy.getY() - GameConfig.TILE_SIZE / 2,
                        "-" + damage);
            }
            lastHpSnapshot.put(enemy, currentHp);
        }
    }

    private void pruneStaleSnapshots(GameState state) {
        Hero hero = state.getHero();
        List<Enemy> enemies = state.getEnemies();
        lastHpSnapshot.keySet().removeIf(c -> c != hero && (enemies == null || !enemies.contains(c)));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Hit flash
    // ═══════════════════════════════════════════════════════════════════════

    private void registerHit(Enemy enemy) {
        hitFlashes.put(enemy, System.currentTimeMillis());
    }

    private boolean isFlashing(Enemy enemy) {
        Long t = hitFlashes.get(enemy);
        return t != null && System.currentTimeMillis() - t < HIT_FLASH_MS;
    }

    public void drawHitFlash(Graphics2D g2, Enemy enemy, int px, int py) {
        if (!isFlashing(enemy))
            return;
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        g2.setColor(HIT_FLASH_COLOR);
        g2.fillRect(px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        g2.setComposite(prev);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Damage numbers
    // ═══════════════════════════════════════════════════════════════════════

    private void spawnDamageNumber(int x, int y, String text) {
        damageNumbers.add(new DamageNumber(x, y, text));
    }

    public void drawDamageNumbers(Graphics2D g2) {
        long now = System.currentTimeMillis();
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));

        Iterator<DamageNumber> it = damageNumbers.iterator();
        while (it.hasNext()) {
            DamageNumber dn = it.next();
            long age = now - dn.spawnTime;
            if (age > DAMAGE_NUMBER_LIFETIME_MS) {
                it.remove();
                continue;
            }
            float alpha = 1.0f - (age / (float) DAMAGE_NUMBER_LIFETIME_MS);
            int floatY = dn.y - (int) (age * DAMAGE_NUMBER_RISE_PX_PER_MS);

            Composite prev = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(DAMAGE_NUMBER_COLOR);
            g2.drawString(dn.text, dn.x, floatY);
            g2.setComposite(prev);
        }
    }

    private static final class DamageNumber {
        final int x, y;
        final String text;
        final long spawnTime;

        DamageNumber(int x, int y, String text) {
            this.x = x;
            this.y = y;
            this.text = text;
            this.spawnTime = System.currentTimeMillis();
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Hero feedback
    // ═══════════════════════════════════════════════════════════════════════

    public void drawHeroHurtFlash(Graphics2D g2, int screenWidth, int screenHeight) {
        long now = System.currentTimeMillis();
        if (now >= heroHurtFlashEndMs)
            return;

        long remaining = heroHurtFlashEndMs - now;
        float intensity = remaining / (float) HERO_HURT_FLASH_DURATION_MS;
        int alpha = (int) (HERO_HURT_FLASH_MAX_ALPHA * intensity);

        g2.setColor(new Color(
                HERO_HURT_COLOR.getRed(),
                HERO_HURT_COLOR.getGreen(),
                HERO_HURT_COLOR.getBlue(),
                alpha));
        g2.fillRect(0, 0, screenWidth, screenHeight);
    }

    public void drawAttackCooldownIndicator(Graphics2D g2, Hero hero) {
        AttackCooldownStatus cooldown = hero.getStatusContainer()
                .getStatus(AttackCooldownStatus.class)
                .orElse(null);
        if (cooldown == null)
            return;

        double progress = cooldown.getProgress();
        int size = COOLDOWN_INDICATOR_SIZE;
        int x = (int) hero.getX() - size / 2;
        int y = (int) hero.getY() + GameConfig.TILE_SIZE / 2 + 2;

        g2.setColor(COOLDOWN_BG_COLOR);
        g2.fillOval(x, y, size, size);

        g2.setColor(COOLDOWN_FILL_COLOR);
        g2.fillArc(x + 2, y + 2, size - 4, size - 4, 90, -(int) (360 * progress));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Hitbox rendering — delegated to the registry
    // ═══════════════════════════════════════════════════════════════════════

    public void drawHitboxes(Graphics2D g2, GameState state) {
        for (Hitbox h : state.getHitboxes()) {
            HitboxRendererRegistry.draw(g2, h);
        }
    }
}