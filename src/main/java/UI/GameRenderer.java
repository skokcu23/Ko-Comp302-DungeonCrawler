package UI;

import config.GameConfig;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.gameobjects.*;
import domain.world.GameState;
import domain.world.Map;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Handles all painting for the game screen.
 * GameScreen calls render() each paintComponent(); this class owns no Swing
 * state.
 */
public class GameRenderer {

    private final AnimationManager anim;

    // Facing memory — updated every render pass
    private boolean heroFacingLeft = false;
    private final java.util.Map<Enemy, Boolean> enemyFacingLeft = new java.util.HashMap<>();

    // Sorcerer bolt timing
    private final java.util.Map<Enemy, Long> lastSorcererBoltTime = new java.util.HashMap<>();
    private static final long SORCERER_BOLT_VISUAL_INTERVAL_MS = (long) (GameConfig.SORCERER_PROJECTILE_INTERVAL_SECONDS
            * 1000);

    public GameRenderer(AnimationManager anim) {
        this.anim = anim;
    }

    // ── Top-level entry point ─────────────────────────────────────────────────

    public void renderWorld(Graphics2D g2, GameState state) {
        Map map = state.getMap();
        Hero hero = state.getHero();
        if (map == null)
            return;

        // Observe HP changes from this frame's snapshot vs last frame's.
        // Must run BEFORE we draw anything — registers hit flashes and damage
        // numbers that the draw calls below will then render.
        anim.observeHpChanges(state);

        drawMap(g2, map);
        drawHero(g2, hero);
        drawEnemies(g2, state);
        drawClones(g2, state);

        // Hitboxes draw on top of characters so the swing/projectile is visible.
        anim.drawHitboxes(g2, state);

        // Cooldown indicator under hero, after hitboxes so it sits on top.
        if (hero != null) {
            anim.drawAttackCooldownIndicator(g2, hero);
        }
    }

    public void renderOverlays(Graphics2D g2, int screenWidth, int screenHeight) {
        anim.drawDamageNumbers(g2);
        anim.drawHeroHurtFlash(g2, screenWidth, screenHeight);
    }

    public void renderVignette(Graphics2D g2) {
        drawVignette(g2);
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

    // ── Map ───────────────────────────────────────────────────────────────────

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

    private void drawObject(Graphics2D g2, GameObject obj, int px, int py) {
        int m = 2;
        int s = GameConfig.TILE_SIZE - m * 2;

        if (obj instanceof Obstacle && "candle".equals(obj.getType())) {
            if (SpriteRegistry.CANDLE_FRAMES != null && SpriteRegistry.CANDLE_BASE_FRAMES != null) {
                int frame = (int) ((System.currentTimeMillis() / 180) % SpriteRegistry.CANDLE_FRAMES.length);
                g2.drawImage(SpriteRegistry.CANDLE_BASE_FRAMES[frame], px, py,
                        GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                g2.drawImage(SpriteRegistry.CANDLE_FRAMES[frame], px, py - GameConfig.TILE_SIZE,
                        GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(new Color(255, 200, 60));
                g2.fillOval(px + m, py + m, s, s);
            }
        } else if (obj instanceof Obstacle) {
            if (SpriteRegistry.WALL_STONE != null) {
                g2.drawImage(SpriteRegistry.WALL_STONE, px, py,
                        GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(new Color(60, 60, 60));
                g2.fillRect(px + m, py + m, s, s);
            }
        } else if (obj instanceof Chest chest) {
            BufferedImage chestSprite = chest.getItems().isEmpty()
                    ? SpriteRegistry.CHEST_OPEN
                    : SpriteRegistry.CHEST_CLOSED;
            if (chestSprite == null)
                chestSprite = SpriteRegistry.CHEST;
            if (chestSprite != null) {
                g2.drawImage(chestSprite, px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(new Color(180, 130, 50));
                g2.fillRect(px + m, py + m, s, s);
            }
        } else if (obj instanceof Item item) {
            int bob = (int) (Math.sin(System.currentTimeMillis() / 400.0 + px * 0.3) * 3);
            BufferedImage itemSprite = getItemSprite(item.getType());
            if (itemSprite != null) {
                g2.drawImage(itemSprite, px, py + bob, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(new Color(50, 200, 80));
                g2.fillOval(px + m, py + m + bob, s, s);
            }
        }
    }

    // ── Hero ──────────────────────────────────────────────────────────────────

    private void drawHero(Graphics2D g2, Hero hero) {
        if (hero == null)
            return;

        int drawX = (int) hero.getX() - GameConfig.TILE_SIZE / 2;
        int drawY = (int) hero.getY() - GameConfig.TILE_SIZE / 2;
        int w = GameConfig.TILE_SIZE;
        int h = GameConfig.TILE_SIZE;

        drawCharacterShadow(g2, (int) hero.getX(), drawY);

        if (hero.getVx() < 0)
            heroFacingLeft = true;
        else if (hero.getVx() > 0)
            heroFacingLeft = false;
        boolean facingLeft = heroFacingLeft;

        boolean isIdle = hero.getVx() == 0 && hero.getVy() == 0;
        if (SpriteRegistry.HERO != null) {
            BufferedImage frame = isIdle ? SpriteRegistry.HERO[0]
                    : SpriteRegistry.HERO[anim.getAnimationFrame()];
            if (facingLeft)
                g2.drawImage(frame, drawX + w, drawY, -w, h, null);
            else
                g2.drawImage(frame, drawX, drawY, w, h, null);
        } else {
            g2.setColor(new Color(50, 120, 220));
            g2.fillOval(drawX, drawY, w, h);
        }

        drawWeaponInHand(g2, hero, drawX, drawY, w, h, facingLeft);
        anim.drawAttackAnimation(g2, getEquippedWeaponSprite(hero));
    }

    private void drawWeaponInHand(Graphics2D g2, Hero hero,
            int drawX, int drawY, int w, int h, boolean facingLeft) {
        Weapon equipped = hero.getEquippedWeapon();
        if (equipped == null)
            return;
        BufferedImage weapSprite = getItemSprite(equipped.getType());
        if (weapSprite == null)
            return;

        int weapSize = 20;
        int handOffX = facingLeft ? -weapSize + 2 : w - 1;
        int handOffY = h / 2 - weapSize / 2;
        boolean isRanged = "bow".equals(equipped.getType());
        double tilt = isRanged ? (facingLeft ? Math.PI : 0)
                : (facingLeft ? -0.4 : 0.4);

        int pivotX = drawX + handOffX + weapSize / 2;
        int pivotY = drawY + handOffY + weapSize / 2;
        AffineTransform saved = g2.getTransform();
        g2.translate(pivotX, pivotY);
        g2.rotate(tilt);
        if (facingLeft)
            g2.drawImage(weapSprite, -weapSize, -weapSize / 2, weapSize, weapSize, null);
        else
            g2.drawImage(weapSprite, 0, -weapSize / 2, weapSize, weapSize, null);
        g2.setTransform(saved);
    }

    private BufferedImage getEquippedWeaponSprite(Hero hero) {
        Weapon w = hero.getEquippedWeapon();
        if (w == null)
            return SpriteRegistry.SWORD;
        return switch (w.getType()) {
            case "bow" -> SpriteRegistry.BOW;
            case "sword" -> SpriteRegistry.SWORD;
            default -> SpriteRegistry.SWORD;
        };
    }

    // ── Enemies ───────────────────────────────────────────────────────────────

    private void drawEnemies(Graphics2D g2, GameState state) {
        List<Enemy> enemies = state.getEnemies();
        if (enemies == null)
            return;
        Hero hero = state.getHero();
        long now = System.currentTimeMillis();

        for (Enemy enemy : enemies) {
            int ex = (int) enemy.getX() - GameConfig.TILE_SIZE / 2;
            int ey = (int) enemy.getY() - GameConfig.TILE_SIZE / 2;

            drawCharacterShadow(g2, (int) enemy.getX(), ey);

            boolean isSorcerer = "sorcerer".equals(enemy.getType());
            BufferedImage sprite = isSorcerer
                    ? SpriteRegistry.SORCERER[anim.getAnimationFrame()]
                    : SpriteRegistry.KNIGHT[anim.getAnimationFrame()];

            if (enemy.getVx() < 0)
                enemyFacingLeft.put(enemy, true);
            else if (enemy.getVx() > 0)
                enemyFacingLeft.put(enemy, false);
            boolean facingLeft = enemyFacingLeft.getOrDefault(enemy, false);

            if (!isSorcerer)
                drawEnemyWeapon(g2, enemy, ex, ey, facingLeft);

            if (sprite != null) {
                if (facingLeft)
                    g2.drawImage(sprite, ex + GameConfig.TILE_SIZE, ey,
                            -GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                else
                    g2.drawImage(sprite, ex, ey,
                            GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(anim.isFlashing(enemy) ? new Color(255, 80, 80) : new Color(200, 50, 50));
                g2.fillOval(ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
            }

            anim.drawHitFlash(g2, enemy, ex, ey);
            drawHpBar(g2, enemy, ex, ey);

            // Sorcerer magic bolt visual
            if (isSorcerer && hero != null) {
                long lastBolt = lastSorcererBoltTime.getOrDefault(enemy, 0L);
                if (now - lastBolt >= SORCERER_BOLT_VISUAL_INTERVAL_MS) {
                    lastSorcererBoltTime.put(enemy, now);
                    anim.spawnProjectile(
                            enemy.getX(), enemy.getY(),
                            hero.getX(), hero.getY(),
                            300, 2000,
                            GameConfig.SORCERER_ATTACK_RANGE * GameConfig.TILE_SIZE,
                            SpriteRegistry.MAGIC_STAFF, null, 16);
                }
            }
        }
    }

    private void drawEnemyWeapon(Graphics2D g2, Enemy enemy, int ex, int ey, boolean facingLeft) {
        BufferedImage weapSprite = SpriteRegistry.SWORD_DARK;
        if (weapSprite == null)
            return;
        int weapSize = 18;
        int handOffX = facingLeft ? -weapSize + 2 : GameConfig.TILE_SIZE - 2;
        int handOffY = GameConfig.TILE_SIZE / 2 - weapSize / 2;

        AffineTransform saved = g2.getTransform();
        int pivotX = ex + handOffX + weapSize / 2;
        int pivotY = ey + handOffY + weapSize / 2;
        g2.translate(pivotX, pivotY);
        g2.rotate(facingLeft ? -0.4 : 0.4);
        if (facingLeft)
            g2.drawImage(weapSprite, -weapSize, -weapSize / 2, weapSize, weapSize, null);
        else
            g2.drawImage(weapSprite, 0, -weapSize / 2, weapSize, weapSize, null);
        g2.setTransform(saved);
    }

    private void drawHpBar(Graphics2D g2, Enemy enemy, int ex, int ey) {
        int maxHp = "sorcerer".equals(enemy.getType())
                ? GameConfig.SORCERER_STARTING_HP
                : GameConfig.KNIGHT_STARTING_HP;
        int currentHp = Math.max(0, enemy.getStats().getHp());

        int barW = GameConfig.TILE_SIZE, barH = 4;
        int barX = ex, barY = ey - 6;

        g2.setColor(new Color(80, 0, 0));
        g2.fillRect(barX, barY, barW, barH);

        double ratio = Math.min(1.0, (double) currentHp / maxHp);
        Color barColor = ratio > 0.5 ? new Color(50, 200, 50)
                : ratio > 0.25 ? new Color(220, 180, 0)
                        : new Color(220, 50, 50);
        g2.setColor(barColor);
        g2.fillRect(barX, barY, (int) (barW * ratio), barH);
    }

    // ── Shadow clones ─────────────────────────────────────────────────────────

    private void drawClones(Graphics2D g2, GameState state) {
        List<ShadowClone> clones = state.getClones();
        if (clones == null)
            return;
        for (ShadowClone clone : clones) {
            int cx = (int) clone.getX() - GameConfig.TILE_SIZE / 2;
            int cy = (int) clone.getY() - GameConfig.TILE_SIZE / 2;
            if (SpriteRegistry.HERO != null) {
                Composite prev = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
                g2.drawImage(SpriteRegistry.HERO[anim.getAnimationFrame()],
                        cx, cy, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                g2.setComposite(prev);
            } else {
                g2.setColor(new Color(50, 120, 220, 140));
                g2.fillOval(cx, cy, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
            }
        }
    }

    // ── Character shadow ──────────────────────────────────────────────────────

    private void drawCharacterShadow(Graphics2D g2, int cx, int cy) {
        int sw = GameConfig.TILE_SIZE - 8, sh = 6;
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g2.setColor(Color.BLACK);
        g2.fillOval(cx - sw / 2 + 4, cy + GameConfig.TILE_SIZE / 2 - sh / 2, sw, sh);
        g2.setComposite(prev);
    }

    // ── Vignette ──────────────────────────────────────────────────────────────

    private void drawVignette(Graphics2D g2) {
        int w = GameConfig.MAP_PIXEL_WIDTH, h = GameConfig.MAP_PIXEL_HEIGHT;
        java.awt.RadialGradientPaint vignette = new java.awt.RadialGradientPaint(
                w / 2f, h / 2f, Math.max(w, h) * 0.72f,
                new float[] { 0.45f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), new Color(15, 8, 4, 190) });
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        g2.setPaint(vignette);
        g2.fillRect(0, 0, w, h);
        g2.setPaint(null);
        g2.setComposite(prev);
    }

    // ── HUD ───────────────────────────────────────────────────────────────────

    private void drawStats(Graphics2D g2, Hero hero, int x) {
        domain.character.Stats stats = hero.getStats();
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString("STATS", x + 10, 25);

        drawStatBar(g2, x + 10, 35, 175, 10,
                stats.getHp(), GameConfig.HERO_STARTING_HP,
                new Color(200, 50, 50), new Color(50, 180, 50), "HP");
        drawStatBar(g2, x + 10, 55, 175, 10,
                stats.getEnergy(), GameConfig.HERO_STARTING_ENERGY,
                new Color(60, 60, 60), new Color(60, 180, 220), "EN");

        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("MANA:   " + stats.getMana(), x + 10, 75);
        g2.drawString("STR:    " + stats.getStr(), x + 10, 90);
        g2.drawString("DEF:    " + stats.getDef(), x + 10, 105);
    }

    private void drawInventory(Graphics2D g2, Hero hero, int hudX) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("INVENTORY", hudX + 10, 163);

        int slotSize = 40, cols = 4, rows = 4;
        int gridX = hudX + 10, gridY = 170;

        domain.gameobjects.Inventory inv = hero.getInventory();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                drawSlot(g2, gridX + col * slotSize, gridY + row * slotSize,
                        slotSize, inv.getItem(row * cols + col), false);
            }
        }

        int equipY = gridY + rows * slotSize + 20;
        int startX = hudX + 5, bigSlot = 48;
        int eq1X = startX, eq2X = startX + bigSlot + 6, eq3X = startX + (bigSlot + 6) * 2;

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("EQUIPPED", hudX + 10, equipY - 4);

        drawEquipSlot(g2, eq1X, equipY, bigSlot, hero.getEquippedWeapon(), "WPN", new Color(180, 130, 60));
        drawEquipSlot(g2, eq2X, equipY, bigSlot, hero.getEquippedArmor(), "ARM", new Color(80, 120, 180));
        drawEquipSlot(g2, eq3X, equipY, bigSlot, hero.getEquippedRing(), "RNG", new Color(180, 80, 180));

        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.setColor(new Color(160, 160, 160));
        g2.drawString("Weapon", eq1X + 2, equipY + bigSlot + 11);
        g2.drawString("Armor", eq2X + 5, equipY + bigSlot + 11);
        g2.drawString("Ring", eq3X + 8, equipY + bigSlot + 11);

        int bonusY = equipY + bigSlot + 28;
        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(new Color(200, 200, 160));
        Weapon w = hero.getEquippedWeapon();
        Armor a = hero.getEquippedArmor();
        Ring r = hero.getEquippedRing();
        if (w != null)
            g2.drawString("+" + w.getAtk() + " ATK  (" + w.getType() + ")", hudX + 10, bonusY);
        if (a != null)
            g2.drawString("+" + a.getDefBonus() + " DEF  (" + a.getType() + ")", hudX + 10, bonusY + 16);
        if (r != null)
            g2.drawString("+" + r.getStrBonus() + " STR  (" + r.getType() + ")", hudX + 10, bonusY + 32);
    }

    private void drawSlot(Graphics2D g2, int sx, int sy, int size, Item item, boolean highlight) {
        g2.setColor(highlight ? new Color(90, 90, 110) : new Color(60, 60, 75));
        g2.fillRect(sx, sy, size - 2, size - 2);
        g2.setColor(highlight ? new Color(180, 160, 80) : Color.GRAY);
        g2.drawRect(sx, sy, size - 2, size - 2);
        if (item == null)
            return;

        BufferedImage sprite = getItemSprite(item.getType());
        if (sprite != null) {
            g2.drawImage(sprite, sx + 4, sy + 4, size - 10, size - 10, null);
        } else {
            g2.setColor(itemColor(item.getType()));
            g2.fillOval(sx + 6, sy + 6, size - 14, size - 14);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            g2.drawString(item.getType().substring(0, 1).toUpperCase(), sx + 14, sy + 26);
        }
    }

    private void drawEquipSlot(Graphics2D g2, int sx, int sy, int size,
            Item item, String emptyLabel, Color accentColor) {
        g2.setColor(item != null ? new Color(50, 55, 70) : new Color(40, 40, 50));
        g2.fillRect(sx, sy, size, size);
        g2.setColor(accentColor);
        g2.setStroke(new BasicStroke(item != null ? 2f : 1f));
        g2.drawRect(sx, sy, size, size);
        g2.setStroke(new BasicStroke(1f));

        if (item != null) {
            BufferedImage sprite = getItemSprite(item.getType());
            if (sprite != null) {
                g2.drawImage(sprite, sx + 4, sy + 4, size - 8, size - 8, null);
            } else {
                g2.setColor(accentColor);
                g2.fillOval(sx + 8, sy + 8, size - 16, size - 16);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                g2.drawString(item.getType().substring(0, 1).toUpperCase(),
                        sx + size / 2 - 4, sy + size / 2 + 4);
            }
        } else {
            g2.setColor(new Color(90, 90, 90));
            g2.setFont(new Font("Monospaced", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyLabel,
                    sx + (size - fm.stringWidth(emptyLabel)) / 2,
                    sy + size / 2 + 4);
        }
    }

    private void drawHudButtons(Graphics2D g2, int x, int hudWidth,
            Rectangle saveBtnBounds, boolean saveBtnHovered,
            Rectangle mainMenuBtnBounds, boolean mainMenuBtnHovered) {
        int btnW = 160, btnH = 36;
        int btnX = x + (hudWidth - btnW) / 2;
        int btnY = GameConfig.MAP_PIXEL_HEIGHT - btnH - 120;
        if (saveBtnBounds != null) {
            saveBtnBounds.setBounds(btnX, btnY, btnW, btnH);
        }
        drawHudBtn(g2, "SAVE GAME", btnX, btnY, btnW, btnH, saveBtnHovered);

        int mmY = btnY - btnH - 8;
        if (mainMenuBtnBounds != null) {
            mainMenuBtnBounds.setBounds(btnX, mmY, btnW, btnH);
        }
        drawHudBtn(g2, "MAIN MENU", btnX, mmY, btnW, btnH, mainMenuBtnHovered);
    }

    private void drawHudBtn(Graphics2D g2, String label,
            int bx, int by, int bw, int bh, boolean hovered) {
        g2.setColor(hovered ? new Color(80, 80, 100) : new Color(60, 60, 75));
        g2.fillRect(bx, by, bw, bh);
        g2.setColor(new Color(100, 100, 120));
        g2.drawRect(bx, by, bw, bh);
        g2.setColor(new Color(220, 215, 200));
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label,
                bx + (bw - fm.stringWidth(label)) / 2,
                by + (bh + fm.getAscent() - fm.getDescent()) / 2);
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

    // ── Sprite / colour helpers ───────────────────────────────────────────────

    public BufferedImage getItemSprite(String type) {
        if (type == null)
            return null;
        return switch (type) {
            case "key" -> SpriteRegistry.KEY;
            case "potion" -> SpriteRegistry.POTION_RED;
            case "scroll" -> SpriteRegistry.SCROLL;
            case "sword" -> SpriteRegistry.SWORD;
            case "bow" -> SpriteRegistry.BOW;
            case "gem" -> SpriteRegistry.GEM;
            case "ring" -> SpriteRegistry.RING;
            case "armor" -> SpriteRegistry.SWORD_FANCY;
            case "food" -> SpriteRegistry.FOOD_BAG;
            default -> null;
        };
    }

    public Color itemColor(String type) {
        if (type == null)
            return Color.GRAY;
        return switch (type) {
            case "potion" -> new Color(200, 50, 50);
            case "sword" -> new Color(180, 180, 220);
            case "bow" -> new Color(180, 130, 60);
            case "scroll" -> new Color(140, 80, 200);
            case "key" -> new Color(220, 200, 60);
            case "gem" -> new Color(60, 200, 200);
            case "ring" -> new Color(200, 160, 60);
            case "armor" -> new Color(100, 150, 200);
            case "food" -> new Color(180, 120, 60);
            default -> new Color(80, 200, 100);
        };
    }
}
