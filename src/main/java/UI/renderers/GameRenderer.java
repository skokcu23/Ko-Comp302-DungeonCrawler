package UI.renderers;

import config.GameConfig;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.gameobjects.Armor;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.gameobjects.Ring;
import domain.gameobjects.Weapon;
import domain.world.GameState;
import domain.world.Map;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;

import UI.managers.AnimationManager;
import UI.registeries.SpriteRegistry;

/**
 * Stateless-ish renderer for the play screen. GameScreen calls render
 * methods each paint pass; this class owns no Swing state of its own.
 *
 * The single piece of state it does carry is per-character facing
 * direction (which way the sprite is mirrored). This is technically a
 * display concern, not a domain one, so it lives here in a HashMap
 * keyed by entity reference. The HashMap is pruned naturally on each
 * frame because we only look up entries for characters present in the
 * current GameState.
 *
 * Top-level entry points:
 * - renderWorld(g, state) — map, characters, hitboxes, cooldown
 * - renderOverlays(g, w, h) — damage numbers, hurt flash
 * - renderVignette(g) — atmospheric darkening
 * - renderHUD(g, ...) — stats, inventory, buttons
 *
 * Adding a new visual element: pick the matching method above and
 * extend it, or add a new render method called from GameScreen.
 */
public class GameRenderer {

    // ─── Layout/visual constants ──────────────────────────────────────────

    private static final int HUD_BUTTON_W = 160;
    private static final int HUD_BUTTON_H = 36;
    private static final int INVENTORY_SLOT_SIZE = 40;
    private static final int INVENTORY_COLS = 4;
    private static final int INVENTORY_ROWS = 4;
    private static final int EQUIP_SLOT_SIZE = 48;

    private static final long ITEM_BOB_PERIOD_MS = 400;
    private static final long CANDLE_FRAME_MS = 180;

    // ─── Collaborators ────────────────────────────────────────────────────

    private final AnimationManager anim;

    // ─── Display state (per-entity facing direction) ──────────────────────

    private boolean heroFacingLeft = false;
    private final java.util.Map<Enemy, Boolean> enemyFacingLeft = new HashMap<>();

    public GameRenderer(AnimationManager anim) {
        this.anim = anim;
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Top-level render entry points
    // ═══════════════════════════════════════════════════════════════════════

    public void renderWorld(Graphics2D g2, GameState state) {
        Map map = state.getMap();
        Hero hero = state.getHero();
        if (map == null)
            return;

        // Observe HP changes BEFORE drawing — registers hit flashes and
        // damage numbers that the subsequent draw calls will render.
        anim.observeHpChanges(state);

        drawMap(g2, map);
        drawHero(g2, hero);
        drawEnemies(g2, state);
        drawClones(g2, state);

        // Hitboxes draw on top of characters so swing/projectile visuals
        // are visible over the entities involved.
        anim.drawHitboxes(g2, state);

        if (hero != null) {
            anim.drawAttackCooldownIndicator(g2, hero);
        }
    }

    public void renderOverlays(Graphics2D g2, int screenWidth, int screenHeight) {
        anim.drawDamageNumbers(g2);
        anim.drawHeroHurtFlash(g2, screenWidth, screenHeight);
    }

    public void renderVignette(Graphics2D g2) {
        int w = GameConfig.MAP_PIXEL_WIDTH;
        int h = GameConfig.MAP_PIXEL_HEIGHT;
        RadialGradientPaint vignette = new RadialGradientPaint(
                w / 2f, h / 2f, Math.max(w, h) * 0.72f,
                new float[] { 0.45f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(15, 8, 4, 190) });
        g2.setPaint(vignette);
        g2.fillRect(0, 0, w, h);
        g2.setPaint(null);
    }

    public void renderHUD(Graphics2D g2, Hero hero, int hudWidth,
            Rectangle saveBtnBounds, boolean saveBtnHovered,
            Rectangle mainMenuBtnBounds, boolean mainMenuBtnHovered) {
        int x = GameConfig.MAP_PIXEL_WIDTH;
        g2.setColor(new Color(30, 30, 30));
        g2.fillRect(x, 0, hudWidth, GameConfig.MAP_PIXEL_HEIGHT);
        if (hero == null)
            return;

        drawStats(g2, hero, x);
        drawInventory(g2, hero, x);
        drawHudButtons(g2, x, hudWidth, saveBtnBounds, saveBtnHovered,
                mainMenuBtnBounds, mainMenuBtnHovered);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Map
    // ═══════════════════════════════════════════════════════════════════════

    private void drawMap(Graphics2D g2, Map map) {
        GameObject[][] grid = map.getGrid();
        for (int tx = 0; tx < map.getWidth(); tx++) {
            for (int ty = 0; ty < map.getHeight(); ty++) {
                int px = tx * GameConfig.TILE_SIZE;
                int py = ty * GameConfig.TILE_SIZE;
                drawFloor(g2, px, py);
                GameObject obj = grid[tx][ty];
                if (obj != null)
                    drawObject(g2, obj, px, py);
            }
        }
    }

    private void drawFloor(Graphics2D g2, int px, int py) {
        if (SpriteRegistry.FLOOR_STONE != null) {
            g2.drawImage(SpriteRegistry.FLOOR_STONE, px, py,
                    GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
        } else {
            g2.setColor(new Color(220, 215, 200));
            g2.fillRect(px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        }
    }

    /**
     * Dispatches by special-cases first (animated/stateful), then falls
     * through to the registry's static sprite lookup for everything else.
     */
    private void drawObject(Graphics2D g2, GameObject obj, int px, int py) {
        String type = obj.getType();

        if ("candle".equals(type) && SpriteRegistry.CANDLE_FRAMES != null) {
            drawAnimatedCandle(g2, px, py);
            return;
        }
        if (obj instanceof Chest chest) {
            drawChest(g2, chest, px, py);
            return;
        }

        drawSimpleObject(g2, obj, px, py);
    }

    private void drawAnimatedCandle(Graphics2D g2, int px, int py) {
        int frame = (int) ((System.currentTimeMillis() / CANDLE_FRAME_MS)
                % SpriteRegistry.CANDLE_FRAMES.length);
        g2.drawImage(SpriteRegistry.CANDLE_BASE_FRAMES[frame], px, py,
                GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
        g2.drawImage(SpriteRegistry.CANDLE_FRAMES[frame], px, py - GameConfig.TILE_SIZE,
                GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
    }

    private void drawChest(Graphics2D g2, Chest chest, int px, int py) {
        BufferedImage sprite = chest.isOpen()
                ? SpriteRegistry.CHEST_OPEN
                : SpriteRegistry.CHEST_CLOSED;
        if (sprite != null) {
            g2.drawImage(sprite, px, py,
                    GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
        } else {
            drawColorFallback(g2, "chest", px, py, 0);
        }
    }

    private void drawSimpleObject(Graphics2D g2, GameObject obj, int px, int py) {
        int bob = (obj instanceof Item) ? itemBobOffset(px) : 0;
        BufferedImage sprite = SpriteRegistry.spriteFor(obj.getType());
        if (sprite != null) {
            g2.drawImage(sprite, px, py + bob,
                    GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
        } else {
            drawColorFallback(g2, obj.getType(), px, py, bob);
        }
    }

    private int itemBobOffset(int px) {
        // Phase by px so items don't all bob in sync.
        return (int) (Math.sin(
                System.currentTimeMillis() / (double) ITEM_BOB_PERIOD_MS + px * 0.3) * 3);
    }

    private void drawColorFallback(Graphics2D g2, String type, int px, int py, int bob) {
        int m = 2;
        int s = GameConfig.TILE_SIZE - m * 2;
        g2.setColor(SpriteRegistry.colorFor(type));
        g2.fillOval(px + m, py + m + bob, s, s);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Characters — hero, enemies, clones
    // ═══════════════════════════════════════════════════════════════════════

    private void drawHero(Graphics2D g2, Hero hero) {
        if (hero == null)
            return;

        int drawX = (int) hero.getX() - GameConfig.TILE_SIZE / 2;
        int drawY = (int) hero.getY() - GameConfig.TILE_SIZE / 2;
        drawCharacterShadow(g2, (int) hero.getX(), drawY);

        heroFacingLeft = updateFacing(heroFacingLeft, hero.getVx());

        BufferedImage[] frames = SpriteRegistry.characterFrames("hero");
        if (frames != null) {
            boolean idle = hero.getVx() == 0 && hero.getVy() == 0;
            BufferedImage frame = idle ? frames[0] : frames[anim.getAnimationFrame()];
            drawSpriteMaybeMirrored(g2, frame, drawX, drawY,
                    GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, heroFacingLeft);
        } else {
            g2.setColor(new Color(50, 120, 220));
            g2.fillOval(drawX, drawY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        }

        drawHeldWeapon(g2, hero, drawX, drawY, heroFacingLeft);
    }

    private void drawEnemies(Graphics2D g2, GameState state) {
        List<Enemy> enemies = state.getEnemies();
        if (enemies == null)
            return;

        for (Enemy enemy : enemies) {
            drawEnemy(g2, enemy);
        }
    }

    private void drawEnemy(Graphics2D g2, Enemy enemy) {
        int ex = (int) enemy.getX() - GameConfig.TILE_SIZE / 2;
        int ey = (int) enemy.getY() - GameConfig.TILE_SIZE / 2;

        drawCharacterShadow(g2, (int) enemy.getX(), ey);

        boolean facingLeft = updateEnemyFacing(enemy);

        // Held weapon drawn under sprite so it appears in hand.
        BufferedImage weapon = SpriteRegistry.enemyWeaponSprite(enemy.getType());
        if (weapon != null) {
            drawEnemyHeldWeapon(g2, weapon, ex, ey, facingLeft);
        }

        BufferedImage[] frames = SpriteRegistry.characterFrames(enemy.getType());
        if (frames != null) {
            BufferedImage frame = frames[anim.getAnimationFrame()];
            drawSpriteMaybeMirrored(g2, frame, ex, ey,
                    GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, facingLeft);
        } else {
            g2.setColor(new Color(200, 50, 50));
            g2.fillOval(ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        }

        anim.drawHitFlash(g2, enemy, ex, ey);
        drawHpBar(g2, enemy, ex, ey);
    }

    private boolean updateEnemyFacing(Enemy enemy) {
        boolean current = enemyFacingLeft.getOrDefault(enemy, false);
        boolean next = updateFacing(current, enemy.getVx());
        enemyFacingLeft.put(enemy, next);
        return next;
    }

    /**
     * Returns the new facing direction given the previous facing and the
     * current X velocity. Sticky when velocity is zero — the character
     * keeps facing the way they last moved.
     */
    private boolean updateFacing(boolean wasFacingLeft, double vx) {
        if (vx < 0)
            return true;
        if (vx > 0)
            return false;
        return wasFacingLeft;
    }

    private void drawClones(Graphics2D g2, GameState state) {
        List<ShadowClone> clones = state.getClones();
        if (clones == null)
            return;

        BufferedImage[] heroFrames = SpriteRegistry.characterFrames("hero");
        for (ShadowClone clone : clones) {
            int cx = (int) clone.getX() - GameConfig.TILE_SIZE / 2;
            int cy = (int) clone.getY() - GameConfig.TILE_SIZE / 2;

            if (heroFrames != null) {
                Composite prev = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
                g2.drawImage(heroFrames[anim.getAnimationFrame()], cx, cy,
                        GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                g2.setComposite(prev);
            } else {
                g2.setColor(new Color(50, 120, 220, 140));
                g2.fillOval(cx, cy, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
            }
        }
    }

    private void drawCharacterShadow(Graphics2D g2, int cx, int cy) {
        int sw = GameConfig.TILE_SIZE - 8;
        int sh = 6;
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g2.setColor(Color.BLACK);
        g2.fillOval(cx - sw / 2 + 4, cy + GameConfig.TILE_SIZE / 2 - sh / 2, sw, sh);
        g2.setComposite(prev);
    }

    /**
     * Draws a sprite, optionally horizontally mirrored. Centralised so
     * facing-left logic is in one place — every character drawing path
     * goes through this.
     */
    private void drawSpriteMaybeMirrored(Graphics2D g2, BufferedImage sprite,
            int x, int y, int w, int h, boolean mirror) {
        if (mirror) {
            g2.drawImage(sprite, x + w, y, -w, h, null);
        } else {
            g2.drawImage(sprite, x, y, w, h, null);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // Held weapons (visual decor, not combat)
    // ═══════════════════════════════════════════════════════════════════════

    private void drawHeldWeapon(Graphics2D g2, Hero hero,
            int drawX, int drawY, boolean facingLeft) {
        Weapon equipped = hero.getEquippedWeapon();
        if (equipped == null)
            return;
        BufferedImage sprite = SpriteRegistry.spriteFor(equipped.getType());
        if (sprite == null)
            return;

        int weapSize = 20;
        int handOffX = facingLeft ? -weapSize + 2 : GameConfig.TILE_SIZE - 1;
        int handOffY = GameConfig.TILE_SIZE / 2 - weapSize / 2;

        boolean isRanged = "bow".equals(equipped.getType());
        double tilt = isRanged
                ? (facingLeft ? Math.PI : 0)
                : (facingLeft ? -0.4 : 0.4);

        drawAttachedWeapon(g2, sprite, drawX + handOffX, drawY + handOffY,
                weapSize, facingLeft, tilt);
    }

    private void drawEnemyHeldWeapon(Graphics2D g2, BufferedImage sprite,
            int ex, int ey, boolean facingLeft) {
        int weapSize = 18;
        int handOffX = facingLeft ? -weapSize + 2 : GameConfig.TILE_SIZE - 2;
        int handOffY = GameConfig.TILE_SIZE / 2 - weapSize / 2;
        double tilt = facingLeft ? -0.4 : 0.4;

        drawAttachedWeapon(g2, sprite, ex + handOffX, ey + handOffY,
                weapSize, facingLeft, tilt);
    }

    private void drawAttachedWeapon(Graphics2D g2, BufferedImage sprite,
            int weapX, int weapY, int weapSize,
            boolean facingLeft, double tilt) {
        AffineTransform saved = g2.getTransform();
        try {
            int pivotX = weapX + weapSize / 2;
            int pivotY = weapY + weapSize / 2;
            g2.translate(pivotX, pivotY);
            g2.rotate(tilt);
            int drawX = facingLeft ? -weapSize : 0;
            g2.drawImage(sprite, drawX, -weapSize / 2, weapSize, weapSize, null);
        } finally {
            g2.setTransform(saved);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // HP bars
    // ═══════════════════════════════════════════════════════════════════════

    private void drawHpBar(Graphics2D g2, Enemy enemy, int ex, int ey) {
        int maxHp = enemyMaxHp(enemy.getType());
        int currentHp = Math.max(0, enemy.getStats().getHp());

        int barW = GameConfig.TILE_SIZE, barH = 4;
        int barX = ex, barY = ey - 6;

        g2.setColor(new Color(80, 0, 0));
        g2.fillRect(barX, barY, barW, barH);

        double ratio = Math.min(1.0, (double) currentHp / maxHp);
        g2.setColor(hpBarColor(ratio));
        g2.fillRect(barX, barY, (int) (barW * ratio), barH);
    }

    private int enemyMaxHp(String type) {
        return switch (type) {
            case "sorcerer" -> GameConfig.SORCERER_STARTING_HP;
            case "knight" -> GameConfig.KNIGHT_STARTING_HP;
            default -> GameConfig.KNIGHT_STARTING_HP;
        };
    }

    private Color hpBarColor(double ratio) {
        if (ratio > 0.5)
            return new Color(50, 200, 50);
        if (ratio > 0.25)
            return new Color(220, 180, 0);
        return new Color(220, 50, 50);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // HUD
    // ═══════════════════════════════════════════════════════════════════════

    private void drawStats(Graphics2D g2, Hero hero, int x) {
        domain.character.Stats stats = hero.getStats();
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString("STATS", x + 10, 25);

        drawStatBar(g2, x + 10, 35, 175, 10,
                stats.getHp(), GameConfig.HERO_STARTING_HP,
                new Color(200, 50, 50), new Color(50, 180, 50), "HP");
        drawStatBar(g2, x + 10, 52, 175, 10,
                stats.getEnergy(), GameConfig.HERO_STARTING_ENERGY,
                new Color(60, 60, 60), new Color(220, 190, 30), "EN");
        drawStatBar(g2, x + 10, 69, 175, 10,
                stats.getMana(), GameConfig.HERO_STARTING_MANA,
                new Color(30, 30, 80), new Color(60, 100, 255), "MP");

        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("STR:    " + stats.getStr(), x + 10, 90);
        g2.drawString("DEF:    " + stats.getDef(), x + 10, 105);
    }

    private void drawStatBar(Graphics2D g2, int x, int y, int w, int h,
            int current, int max,
            Color emptyColor, Color fillColor, String label) {
        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString(label, x, y + h - 1);

        int barX = x + 22, barW = w - 22;
        double ratio = max > 0 ? Math.min(1.0, (double) current / max) : 0;

        g2.setColor(emptyColor);
        g2.fillRoundRect(barX, y, barW, h, 4, 4);
        g2.setColor(fillColor);
        g2.fillRoundRect(barX, y, (int) (barW * ratio), h, 4, 4);
        g2.setColor(new Color(0, 0, 0, 120));
        g2.drawRoundRect(barX, y, barW, h, 4, 4);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.setColor(Color.WHITE);
        String val = current + "/" + max;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(val, barX + (barW - fm.stringWidth(val)) / 2, y + h - 1);
    }

    private void drawInventory(Graphics2D g2, Hero hero, int hudX) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("INVENTORY", hudX + 10, 163);

        int gridX = hudX + 10, gridY = 170;
        Inventory inv = hero.getInventory();
        for (int row = 0; row < INVENTORY_ROWS; row++) {
            for (int col = 0; col < INVENTORY_COLS; col++) {
                drawSlot(g2,
                        gridX + col * INVENTORY_SLOT_SIZE,
                        gridY + row * INVENTORY_SLOT_SIZE,
                        INVENTORY_SLOT_SIZE,
                        inv.getItem(row * INVENTORY_COLS + col));
            }
        }

        drawEquipmentRow(g2, hero, hudX, gridY + INVENTORY_ROWS * INVENTORY_SLOT_SIZE + 20);
    }

    private void drawEquipmentRow(Graphics2D g2, Hero hero, int hudX, int equipY) {
        int startX = hudX + 5;
        int eq1X = startX;
        int eq2X = startX + EQUIP_SLOT_SIZE + 6;
        int eq3X = startX + (EQUIP_SLOT_SIZE + 6) * 2;

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("EQUIPPED", hudX + 10, equipY - 4);

        drawEquipSlot(g2, eq1X, equipY, hero.getEquippedWeapon(), "WPN",
                new Color(180, 130, 60));
        drawEquipSlot(g2, eq2X, equipY, hero.getEquippedArmor(), "ARM",
                new Color(80, 120, 180));
        drawEquipSlot(g2, eq3X, equipY, hero.getEquippedRing(), "RNG",
                new Color(180, 80, 180));

        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.setColor(new Color(160, 160, 160));
        g2.drawString("Weapon", eq1X + 2, equipY + EQUIP_SLOT_SIZE + 11);
        g2.drawString("Armor", eq2X + 5, equipY + EQUIP_SLOT_SIZE + 11);
        g2.drawString("Ring", eq3X + 8, equipY + EQUIP_SLOT_SIZE + 11);

        drawEquipmentBonuses(g2, hero, hudX, equipY + EQUIP_SLOT_SIZE + 28);
    }

    private void drawEquipmentBonuses(Graphics2D g2, Hero hero, int hudX, int y) {
        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(new Color(200, 200, 160));
        Weapon w = hero.getEquippedWeapon();
        Armor a = hero.getEquippedArmor();
        Ring r = hero.getEquippedRing();
        if (w != null)
            g2.drawString("+" + w.getAtk() + " ATK  (" + w.getType() + ")", hudX + 10, y);
        if (a != null)
            g2.drawString("+" + a.getDefBonus() + " DEF  (" + a.getType() + ")", hudX + 10, y + 16);
        if (r != null)
            g2.drawString("+" + r.getStrBonus() + " STR  (" + r.getType() + ")", hudX + 10, y + 32);
    }

    private void drawSlot(Graphics2D g2, int sx, int sy, int size, Item item) {
        g2.setColor(new Color(60, 60, 75));
        g2.fillRect(sx, sy, size - 2, size - 2);
        g2.setColor(Color.GRAY);
        g2.drawRect(sx, sy, size - 2, size - 2);
        if (item == null)
            return;

        BufferedImage sprite = SpriteRegistry.spriteFor(item.getType());
        if (sprite != null) {
            g2.drawImage(sprite, sx + 4, sy + 4, size - 10, size - 10, null);
        } else {
            g2.setColor(SpriteRegistry.colorFor(item.getType()));
            g2.fillOval(sx + 6, sy + 6, size - 14, size - 14);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.drawString(item.getType().substring(0, 1).toUpperCase(), sx + 14, sy + 26);
        }
    }

    private void drawEquipSlot(Graphics2D g2, int sx, int sy,
            Item item, String emptyLabel, Color accentColor) {
        g2.setColor(item != null ? new Color(50, 55, 70) : new Color(40, 40, 50));
        g2.fillRect(sx, sy, EQUIP_SLOT_SIZE, EQUIP_SLOT_SIZE);
        g2.setColor(accentColor);
        g2.setStroke(new BasicStroke(item != null ? 2f : 1f));
        g2.drawRect(sx, sy, EQUIP_SLOT_SIZE, EQUIP_SLOT_SIZE);
        g2.setStroke(new BasicStroke(1f));

        if (item == null) {
            g2.setColor(new Color(90, 90, 90));
            g2.setFont(new Font("Monospaced", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyLabel,
                    sx + (EQUIP_SLOT_SIZE - fm.stringWidth(emptyLabel)) / 2,
                    sy + EQUIP_SLOT_SIZE / 2 + 4);
            return;
        }

        BufferedImage sprite = SpriteRegistry.spriteFor(item.getType());
        if (sprite != null) {
            g2.drawImage(sprite, sx + 4, sy + 4,
                    EQUIP_SLOT_SIZE - 8, EQUIP_SLOT_SIZE - 8, null);
        } else {
            g2.setColor(accentColor);
            g2.fillOval(sx + 8, sy + 8, EQUIP_SLOT_SIZE - 16, EQUIP_SLOT_SIZE - 16);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Monospaced", Font.BOLD, 10));
            g2.drawString(item.getType().substring(0, 1).toUpperCase(),
                    sx + EQUIP_SLOT_SIZE / 2 - 4, sy + EQUIP_SLOT_SIZE / 2 + 4);
        }
    }

    private void drawHudButtons(Graphics2D g2, int x, int hudWidth,
            Rectangle saveBtnBounds, boolean saveBtnHovered,
            Rectangle mainMenuBtnBounds, boolean mainMenuBtnHovered) {
        int btnX = x + (hudWidth - HUD_BUTTON_W) / 2;
        int btnY = GameConfig.MAP_PIXEL_HEIGHT - HUD_BUTTON_H - 120;

        if (saveBtnBounds != null) {
            saveBtnBounds.setBounds(btnX, btnY, HUD_BUTTON_W, HUD_BUTTON_H);
        }
        drawHudBtn(g2, "SAVE GAME", btnX, btnY, saveBtnHovered);

        int mmY = btnY - HUD_BUTTON_H - 8;
        if (mainMenuBtnBounds != null) {
            mainMenuBtnBounds.setBounds(btnX, mmY, HUD_BUTTON_W, HUD_BUTTON_H);
        }
        drawHudBtn(g2, "MAIN MENU", btnX, mmY, mainMenuBtnHovered);
    }

    private void drawHudBtn(Graphics2D g2, String label, int bx, int by, boolean hovered) {
        g2.setColor(hovered ? new Color(80, 80, 100) : new Color(60, 60, 75));
        g2.fillRect(bx, by, HUD_BUTTON_W, HUD_BUTTON_H);
        g2.setColor(new Color(100, 100, 120));
        g2.drawRect(bx, by, HUD_BUTTON_W, HUD_BUTTON_H);
        g2.setColor(new Color(220, 215, 200));
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label,
                bx + (HUD_BUTTON_W - fm.stringWidth(label)) / 2,
                by + (HUD_BUTTON_H + fm.getAscent() - fm.getDescent()) / 2);
    }
}