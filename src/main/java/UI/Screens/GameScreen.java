package UI.Screens;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import domain.action.Action;
import domain.action.ActionContext;
import domain.action.ClickResult;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.Stats;
import domain.character.enemy.Enemy;
import domain.gameobjects.Armor;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.gameobjects.Obstacle;
import domain.gameobjects.Ring;
import domain.gameobjects.Weapon;
import UI.AnimationManager;
import UI.GameListener;
import domain.world.GameState;
import domain.world.Map;
import UI.Screen;
import UI.ScreenManager;
import UI.SpriteRegistry;
import domain.world.Targetable;
import domain.world.World;
import config.GameConfig;
import controller.GameManager;
import domain.character.Character;
import javax.swing.*;
import java.util.List;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.event.*;

public class GameScreen extends JPanel
        implements GameListener, KeyListener, MouseListener, MouseMotionListener, Screen {

    private Rectangle saveBtnBounds;
    private boolean saveBtnHovered = false;
    private Rectangle mainMenuBtnBounds;
    private boolean mainMenuBtnHovered = false;

    private static final int HUD_WIDTH = 200;

    private GameManager gameManager;
    private ScreenManager screenManager;
    private GameState currentState;

    /** All animation state is owned here — GameScreen only calls it. */
    private final AnimationManager anim = new AnimationManager();

    // Procedural candle positions (tile coords), seeded once when map is first drawn
    private final ArrayList<int[]> candlePositions = new ArrayList<>();
    private boolean candlesSeeded = false;

    // Sorcerer bolt visual tracker — spawn a visual projectile once per sorcerer fire interval
    private final java.util.Map<Enemy, Long> lastSorcererBoltTime = new java.util.HashMap<>();
    private static final long SORCERER_BOLT_VISUAL_INTERVAL_MS =
            (long)(GameConfig.SORCERER_PROJECTILE_INTERVAL_SECONDS * 1000);

    // Last-facing memory — characters hold their direction when velocity is zero
    private boolean heroFacingLeft = false;
    private final java.util.Map<Enemy, Boolean> enemyFacingLeft = new java.util.HashMap<>();

    // Screen shake
    private long   shakeStartTime = 0;
    private static final long  SHAKE_DURATION_MS = 250;
    private static final int   SHAKE_INTENSITY   = 4;
    private final java.util.Random shakeRandom   = new java.util.Random();

    public GameScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager   = gameManager;

        SpriteRegistry.init();

        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH + HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        setLayout(null);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        buildHUDPanel();
    }

    // ── Swing HUD overlay ─────────────────────────────────────────────────────

    private void buildHUDPanel() {
        JPanel hudPanel = new JPanel();
        hudPanel.setPreferredSize(new Dimension(HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        hudPanel.setOpaque(false);
        hudPanel.setLayout(new BorderLayout());

        JButton mainMenuBtn = makeHudButton("MAIN MENU");
        mainMenuBtn.addActionListener(e -> goToMainMenu());

        JButton saveBtn = makeHudButton("SAVE GAME");
        saveBtn.addActionListener(e -> showSaveDialog());

        JPanel btnWrapper = new JPanel();
        btnWrapper.setOpaque(false);
        btnWrapper.setLayout(new BoxLayout(btnWrapper, BoxLayout.Y_AXIS));
        btnWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 12, 10));

        mainMenuBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnWrapper.add(mainMenuBtn);
        btnWrapper.add(Box.createVerticalStrut(8));
        btnWrapper.add(saveBtn);

        hudPanel.add(btnWrapper, BorderLayout.SOUTH);
        add(hudPanel, BorderLayout.EAST);
    }

    private JButton makeHudButton(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Monospaced", Font.BOLD, 12));
        btn.setBackground(new Color(60, 60, 75));
        btn.setForeground(new Color(220, 215, 200));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 120), 1));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(HUD_WIDTH - 20, 36));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(80, 80, 100)); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(new Color(60, 60, 75)); }
        });
        return btn;
    }

    private void goToMainMenu() {
        gameManager.pauseGame();
        screenManager.showScreen(ScreenManager.ScreenType.MAIN_MENU);
    }

    private void showSaveDialog() {
        gameManager.pauseGame();

        JTextField nameField = new JTextField(15);
        nameField.setFont(new Font("Monospaced", Font.PLAIN, 14));

        JPanel panel = new JPanel();
        panel.add(new JLabel("Save name: "));
        panel.add(nameField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Save Game",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String saveName = nameField.getText().trim();
            if (!saveName.isBlank()) {
                gameManager.saveGame(saveName);
                JOptionPane.showMessageDialog(this,
                        "Saved as \"" + saveName + "\"",
                        "Game Saved", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        gameManager.resumeGame();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override
    public void onEnter() {
        gameManager.setGameListener(this);
        if (!gameManager.isSessionInitialized()) {
            gameManager.startGame();
        }
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override public void onExit() { }

    @Override
    public void onRepaint(GameState state) {
        this.currentState = state;
        repaint();
    }

    // ── Painting ──────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentState == null) return;

        Graphics2D g2   = (Graphics2D) g;
        Map        map  = currentState.getMap();
        Hero       hero = currentState.getHero();
        if (map == null) return;

        // Advance walk-cycle frame counter
        anim.tick();

        // Screen shake — offset entire transform for SHAKE_DURATION_MS
        java.awt.geom.AffineTransform baseTransform = g2.getTransform();
        long shakeAge = System.currentTimeMillis() - shakeStartTime;
        if (shakeAge < SHAKE_DURATION_MS) {
            float shakeFade = 1f - (float) shakeAge / SHAKE_DURATION_MS;
            int dx = (int)((shakeRandom.nextInt(SHAKE_INTENSITY * 2 + 1) - SHAKE_INTENSITY) * shakeFade);
            int dy = (int)((shakeRandom.nextInt(SHAKE_INTENSITY * 2 + 1) - SHAKE_INTENSITY) * shakeFade);
            g2.translate(dx, dy);
        }

        drawMap(g2, map);
        drawHero(g2, hero);
        drawEnemies(g2);
        drawClones(g2);
        anim.drawProjectiles(g2);
        anim.drawDamageNumbers(g2);

        // Restore transform before vignette + HUD so they don't shake
        g2.setTransform(baseTransform);

        drawVignette(g2);
        drawHUD(g2, hero);
    }

    // ── Map ───────────────────────────────────────────────────────────────────

    private void drawMap(Graphics2D g2, Map map) {
        GameObject[][] grid = map.getGrid();

        // Seed candle positions once per map load: place a candle next to
        // every 5th wall tile (deterministic pseudo-random using tile coords).
        if (!candlesSeeded) {
            candlesSeeded = true;
            candlePositions.clear();
            java.util.Random rng = new java.util.Random(42);
            for (int tx = 1; tx < map.getWidth() - 1; tx++) {
                for (int ty = 1; ty < map.getHeight() - 1; ty++) {
                    GameObject obj = grid[tx][ty];
                    if (obj instanceof domain.gameobjects.Obstacle) {
                        // Try to place a candle on an adjacent empty floor tile
                        int[][] neighbours = {{tx+1,ty},{tx-1,ty},{tx,ty+1},{tx,ty-1}};
                        for (int[] n : neighbours) {
                            if (n[0] >= 0 && n[0] < map.getWidth()
                                    && n[1] >= 0 && n[1] < map.getHeight()
                                    && grid[n[0]][n[1]] == null
                                    && rng.nextInt(12) == 0) {
                                candlePositions.add(new int[]{n[0], n[1]});
                                break;
                            }
                        }
                    }
                }
            }
        }

        for (int tx = 0; tx < map.getWidth(); tx++) {
            for (int ty = 0; ty < map.getHeight(); ty++) {
                int px = tx * GameConfig.TILE_SIZE;
                int py = ty * GameConfig.TILE_SIZE;

                // Floor tile
                drawFloor(g2, px, py);

                GameObject obj = grid[tx][ty];
                if (obj != null) drawObject(g2, obj, px, py);
            }
        }

        // Draw animated candles on top of floor (below characters)
        if (SpriteRegistry.CANDLE_FRAMES != null) {
            int candleFrame = (int)((System.currentTimeMillis() / 180) % 4);
            BufferedImage candleSprite = SpriteRegistry.CANDLE_FRAMES[candleFrame];
            for (int[] pos : candlePositions) {
                int px = pos[0] * GameConfig.TILE_SIZE;
                int py = pos[1] * GameConfig.TILE_SIZE;
                
                // Candle sprite
                g2.drawImage(candleSprite, px, py,
                        GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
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
            // Animated candle placed explicitly in JSON
            int candleFrame = (int)((System.currentTimeMillis() / 180) % 4);
            if (SpriteRegistry.CANDLE_FRAMES != null) {
                // Warm glow underneath
                Composite prev = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
                g2.setColor(new Color(255, 180, 60));
                g2.fillOval(px - 4, py + 10, GameConfig.TILE_SIZE + 8, GameConfig.TILE_SIZE - 6);
                g2.setComposite(prev);
                g2.drawImage(SpriteRegistry.CANDLE_FRAMES[candleFrame], px, py,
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
            // Use open sprite if chest has been opened (items list changed)
            BufferedImage chestSprite = chest.getItems().isEmpty()
                    ? SpriteRegistry.CHEST_OPEN
                    : SpriteRegistry.CHEST_CLOSED;
            if (chestSprite == null) chestSprite = SpriteRegistry.CHEST;
            if (chestSprite != null) {
                g2.drawImage(chestSprite, px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(new Color(180, 130, 50));
                g2.fillRect(px + m, py + m, s, s);
            }
        } else if (obj instanceof Item item) {
            // Bob: gentle sine-wave float up and down (period ~800ms, amplitude 3px)
            int bob = (int)(Math.sin(System.currentTimeMillis() / 400.0 + px * 0.3) * 3);

            

            // Sprite on top of glow, shifted by bob offset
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

    /** Small dark oval drawn under a character to give a grounded shadow effect. */
    private void drawCharacterShadow(Graphics2D g2, int cx, int cy) {
        int sw = GameConfig.TILE_SIZE - 8;
        int sh = 6;
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g2.setColor(new Color(0, 0, 0));
        g2.fillOval(cx - sw / 2 + 4, cy + GameConfig.TILE_SIZE / 2 - sh / 2, sw, sh);
        g2.setComposite(prev);
    }

    private void drawHero(Graphics2D g2, Hero hero) {
        if (hero == null) return;

        int drawX = (int) hero.getX() - GameConfig.TILE_SIZE / 2;
        int drawY = (int) hero.getY() - GameConfig.TILE_SIZE / 2;
        int  w    = GameConfig.TILE_SIZE;
        int  h    = GameConfig.TILE_SIZE;

        // Shadow beneath hero
        drawCharacterShadow(g2, (int) hero.getX(), drawY);

        // Update facing only while moving; hold last direction when stopped
        if (hero.getVx() < 0) heroFacingLeft = true;
        else if (hero.getVx() > 0) heroFacingLeft = false;
        boolean facingLeft = heroFacingLeft;

        boolean isIdle = hero.getVx() == 0 && hero.getVy() == 0;
        if (SpriteRegistry.HERO != null) {
            BufferedImage frame = isIdle
                    ? SpriteRegistry.HERO[0]
                    : SpriteRegistry.HERO[anim.getAnimationFrame()];
            if (facingLeft) {
                g2.drawImage(frame, drawX + w, drawY, -w, h, null);
            } else {
                g2.drawImage(frame, drawX, drawY, w, h, null);
            }
        } else {
            g2.setColor(new Color(50, 120, 220));
            g2.fillOval(drawX, drawY, w, h);
        }

        // Draw equipped weapon in hand (offset to the right/left of hero)
        drawWeaponInHand(g2, hero, drawX, drawY, w, h, facingLeft);

        // Sword slash drawn over the hero sprite
        anim.drawAttackAnimation(g2, getEquippedWeaponSprite(hero));
    }

    /**
     * Draws the equipped weapon sprite held at the hero's side.
     * For ranged weapons the sprite is angled; for melee it's held upright.
     */
    private void drawWeaponInHand(Graphics2D g2, Hero hero,
                                   int drawX, int drawY, int w, int h, boolean facingLeft) {
        domain.gameobjects.Weapon equipped = hero.getEquippedWeapon();
        if (equipped == null) return;

        BufferedImage weapSprite = getItemSprite(equipped.getType());
        if (weapSprite == null) return;

        int weapSize = 20;
        // Hand position: beside the hero sprite, vertically centred
        int handOffX = facingLeft ? -weapSize + 4 : w - 4;
        int handOffY = h / 2 - weapSize / 2;

        AffineTransform saved = g2.getTransform();

        // Angle: ranged weapons point outward, melee held upright at slight tilt
        boolean isRanged = "bow".equals(equipped.getType());
        double tilt = isRanged ? (facingLeft ? Math.PI : 0)
                               : (facingLeft ? -0.4 : 0.4);

        int pivotX = drawX + handOffX + weapSize / 2;
        int pivotY = drawY + handOffY + weapSize / 2;

        g2.translate(pivotX, pivotY);
        g2.rotate(tilt);
        if (facingLeft) {
            g2.drawImage(weapSprite, -weapSize, -weapSize / 2, weapSize, weapSize, null);
        } else {
            g2.drawImage(weapSprite, 0, -weapSize / 2, weapSize, weapSize, null);
        }
        g2.setTransform(saved);
    }

    /** Returns the sprite to use for the slash animation (matches equipped weapon). */
    private BufferedImage getEquippedWeaponSprite(Hero hero) {
        domain.gameobjects.Weapon w = hero.getEquippedWeapon();
        if (w == null) return SpriteRegistry.SWORD;
        return switch (w.getType()) {
            case "bow"    -> SpriteRegistry.BOW;
            case "sword"  -> SpriteRegistry.SWORD;
            default       -> SpriteRegistry.SWORD;
        };
    }

    // ── Enemies ───────────────────────────────────────────────────────────────

    private void drawEnemies(Graphics2D g2) {
        List<Enemy> enemies = currentState.getEnemies();
        if (enemies == null) return;

        Hero hero = currentState.getHero();
        long now  = System.currentTimeMillis();

        for (Enemy enemy : enemies) {
            int ex = (int) enemy.getX() - GameConfig.TILE_SIZE / 2;
            int ey = (int) enemy.getY() - GameConfig.TILE_SIZE / 2;

            // Shadow beneath enemy
            drawCharacterShadow(g2, (int) enemy.getX(), ey);

            boolean isSorcerer = "sorcerer".equals(enemy.getType());
            BufferedImage sprite = isSorcerer
                    ? SpriteRegistry.SORCERER[anim.getAnimationFrame()]
                    : SpriteRegistry.KNIGHT[anim.getAnimationFrame()];

            // Update facing memory; hold last direction when stopped
            if (enemy.getVx() < 0) enemyFacingLeft.put(enemy, true);
            else if (enemy.getVx() > 0) enemyFacingLeft.put(enemy, false);
            boolean facingLeft = enemyFacingLeft.getOrDefault(enemy, false);

            // Draw weapon held by knight
            if (!isSorcerer) {
                drawEnemyWeapon(g2, enemy, ex, ey, facingLeft);
            }

            if (sprite != null) {
                if (facingLeft) {
                    g2.drawImage(sprite, ex + GameConfig.TILE_SIZE, ey,
                            -GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                } else {
                    g2.drawImage(sprite, ex, ey,
                            GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                }
            } else {
                g2.setColor(anim.isFlashing(enemy) ? new Color(255, 80, 80) : new Color(200, 50, 50));
                g2.fillOval(ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
            }

            // Red flash overlay on hit
            anim.drawHitFlash(g2, enemy, ex, ey);

            // HP bar
            drawHpBar(g2, enemy, ex, ey);

            // Sorcerer: spawn a visual magic bolt toward hero on its fire interval
            if (isSorcerer && hero != null) {
                long lastBolt = lastSorcererBoltTime.getOrDefault(enemy, 0L);
                if (now - lastBolt >= SORCERER_BOLT_VISUAL_INTERVAL_MS) {
                    lastSorcererBoltTime.put(enemy, now);
                    anim.spawnProjectile(
                            enemy.getX(), enemy.getY(),
                            hero.getX(),  hero.getY(),
                            300,  // px/sec — slower than arrow, more menacing
                            2000, // lifetime ms
                            SpriteRegistry.MAGIC_STAFF,
                            new Color(120, 60, 220),  // purple glow
                            16);
                }
            }
        }
    }

    /** Draws a sword sprite held by a knight enemy at its side. */
    private void drawEnemyWeapon(Graphics2D g2, Enemy enemy, int ex, int ey, boolean facingLeft) {
        BufferedImage weapSprite = SpriteRegistry.SWORD_DARK;
        if (weapSprite == null) return;
        int weapSize = 18;
        int handOffX = facingLeft ? -weapSize + 4 : GameConfig.TILE_SIZE - 4;
        int handOffY = GameConfig.TILE_SIZE / 2 - weapSize / 2;

        AffineTransform saved = g2.getTransform();
        int pivotX = ex + handOffX + weapSize / 2;
        int pivotY = ey + handOffY + weapSize / 2;
        g2.translate(pivotX, pivotY);
        g2.rotate(facingLeft ? -0.4 : 0.4);
        if (facingLeft) {
            g2.drawImage(weapSprite, -weapSize, -weapSize / 2, weapSize, weapSize, null);
        } else {
            g2.drawImage(weapSprite, 0, -weapSize / 2, weapSize, weapSize, null);
        }
        g2.setTransform(saved);
    }

    private void drawHpBar(Graphics2D g2, Enemy enemy, int ex, int ey) {
        // maxHp: knight=20, sorcerer=10 (matches CharacterFactory)
        int maxHp     = "sorcerer".equals(enemy.getType())
                ? GameConfig.SORCERER_STARTING_HP
                : GameConfig.KNIGHT_STARTING_HP;
        int currentHp = Math.max(0, enemy.getStats().getHp());

        int barW = GameConfig.TILE_SIZE;
        int barH = 4;
        int barX = ex;
        int barY = ey - 6;

        g2.setColor(new Color(80, 0, 0));
        g2.fillRect(barX, barY, barW, barH);

        double ratio = Math.min(1.0, (double) currentHp / maxHp);
        // Green → yellow → red based on health
        Color barColor = ratio > 0.5
                ? new Color(50, 200, 50)
                : ratio > 0.25 ? new Color(220, 180, 0) : new Color(220, 50, 50);
        g2.setColor(barColor);
        g2.fillRect(barX, barY, (int) (barW * ratio), barH);
    }

    // ── Shadow clones ─────────────────────────────────────────────────────────

    private void drawClones(Graphics2D g2) {
        List<ShadowClone> clones = currentState.getClones();
        if (clones == null) return;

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

    // ── Vignette ──────────────────────────────────────────────────────────────

    private void drawVignette(Graphics2D g2) {
        int w = GameConfig.MAP_PIXEL_WIDTH;
        int h = GameConfig.MAP_PIXEL_HEIGHT;
        // Radial gradient: transparent in centre, dark brown at edges
        java.awt.RadialGradientPaint vignette = new java.awt.RadialGradientPaint(
                w / 2f, h / 2f,          // centre
                Math.max(w, h) * 0.72f,  // radius — reaches the corners
                new float[]  { 0.45f, 1.0f },
                new Color[]  { new Color(0, 0, 0, 0), new Color(15, 8, 4, 190) }
        );
        Composite prev = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        g2.setPaint(vignette);
        g2.fillRect(0, 0, w, h);
        g2.setPaint(null);
        g2.setComposite(prev);
    }

    // ── Screen shake trigger ──────────────────────────────────────────────────

    /** Call this whenever the hero takes damage to start the shake. */
    public void triggerScreenShake() {
        shakeStartTime = System.currentTimeMillis();
    }

    // ── HUD ───────────────────────────────────────────────────────────────────

    private void drawHUD(Graphics2D g2, Hero hero) {
        int x = GameConfig.MAP_PIXEL_WIDTH;
        g2.setColor(new Color(30, 30, 30));
        g2.fillRect(x, 0, HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT);

        if (hero == null) return;

        Stats stats = hero.getStats();
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString("STATS", x + 10, 25);

        // HP bar
        drawStatBar(g2, x + 10, 35, 175, 10,
                stats.getHp(), GameConfig.HERO_STARTING_HP,
                new Color(200, 50, 50), new Color(50, 180, 50), "HP");

        // Energy bar
        drawStatBar(g2, x + 10, 55, 175, 10,
                stats.getEnergy(), GameConfig.HERO_STARTING_ENERGY,
                new Color(60, 60, 60), new Color(60, 180, 220), "EN");

        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("MANA:   " + stats.getMana(),   x + 10, 75);
        g2.drawString("STR:    " + stats.getStr(),    x + 10, 90);
        g2.drawString("DEF:    " + stats.getDef(),    x + 10, 105);
        g2.drawString("STR:    " + stats.getStr(),    x + 10, 120);
        g2.drawString("DEF:    " + stats.getDef(),    x + 10, 135);

        drawInventory(g2, hero, x);
        drawHudButtons(g2, x);
    }

    private void drawInventory(Graphics2D g2, Hero hero, int hudX)
     {
         // ── Inventory is broken will fix later ───────────────────────────────────────────────────────────────
        // ── Backpack drawn as background, items drawn on top ──────────────────
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("INVENTORY", hudX + 10, 163);

        // Bag image covers the full 4×4 grid area
        int bagX = hudX + 5;
        int bagY = 168;
        int bagW = 180;  
        int bagH = 180;   

        if (SpriteRegistry.BAG != null) {
            g2.drawImage(SpriteRegistry.BAG, bagX, bagY, bagW, bagH, null);
        } else {
            // fallback dark box
            g2.setColor(new Color(50, 40, 30));
            g2.fillRoundRect(bagX, bagY, bagW, bagH, 8, 8);
        }

        
        int gridOffX = (int)(bagW * 0.17);
        int gridOffY = (int)(bagH * 0.17);
        int gridW    = (int)(bagW*0.7 );
        int gridH    = (int)(bagH*0.8);
        int cellW    = gridW / 4;
        int cellH    = gridH / 4;

        Inventory inv = hero.getInventory();
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                int idx = row * 4 + col;
                int sx  = bagX  +gridOffX+ col * cellW;
                int sy  = bagY  + gridOffY+row * cellH;

                // Draw item sprite inside the bag cell (no slot border — bag image provides it)
                Item item = inv.getItem(idx);
                if (item != null) {
                    int pad = 3;
                    BufferedImage sprite = getItemSprite(item.getType());
                    if (sprite != null) {
                        g2.drawImage(sprite, sx + pad, sy + pad, cellW - pad*2, cellH - pad*2, null);
                    } else {
                        g2.setColor(itemColor(item.getType()));
                        g2.fillOval(sx + pad + 2, sy + pad + 2, cellW - pad*2 - 4, cellH - pad*2 - 4);
                        g2.setColor(Color.WHITE);
                        g2.setFont(new Font("Monospaced", Font.BOLD, 9));
                        g2.drawString(item.getType().substring(0, 1).toUpperCase(), sx + cellW/2 - 3, sy + cellH/2 + 4);
                    }
                }
            }
        }

        // ── Equipment slots (weapon / armor / ring) ───────────────────────────
        int equipY  = bagY + bagH + 20;
        int startX  = hudX + 5;
        int bigSlot = 48;
        int eq1X    = startX;
        int eq2X    = startX + bigSlot + 6;
        int eq3X    = startX + (bigSlot + 6) * 2;

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2.drawString("EQUIPPED", hudX + 10, equipY - 4);

        // Weapon slot
        drawEquipSlot(g2, eq1X, equipY, bigSlot,
                hero.getEquippedWeapon(),
                "WPN", new Color(180, 130, 60));

        // Armor slot
        drawEquipSlot(g2, eq2X, equipY, bigSlot,
                hero.getEquippedArmor(),
                "ARM", new Color(80, 120, 180));

        // Ring slot
        drawEquipSlot(g2, eq3X, equipY, bigSlot,
                hero.getEquippedRing(),
                "RNG", new Color(180, 80, 180));

        // Labels under slots
        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.setColor(new Color(160, 160, 160));
        g2.drawString("Weapon", eq1X + 2,  equipY + bigSlot + 11);
        g2.drawString("Armor",  eq2X + 5,  equipY + bigSlot + 11);
        g2.drawString("Ring",   eq3X + 8,  equipY + bigSlot + 11);

        // Active bonuses summary
        int bonusY = equipY + bigSlot + 28;
        g2.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2.setColor(new Color(200, 200, 160));

        Weapon w = hero.getEquippedWeapon();
        Armor  a = hero.getEquippedArmor();
        Ring   r = hero.getEquippedRing();
        if (w != null) g2.drawString("+" + w.getAtk() + " ATK  (" + w.getType() + ")", hudX + 10, bonusY);
        if (a != null) g2.drawString("+" + a.getDefBonus() + " DEF  (" + a.getType() + ")", hudX + 10, bonusY + 16);
        if (r != null) g2.drawString("+" + r.getStrBonus() + " STR  (" + r.getType() + ")", hudX + 10, bonusY + 32);
    }

    /** Draws one backpack slot (with item sprite or empty). */
    private void drawSlot(Graphics2D g2, int sx, int sy, int size, Item item, boolean highlight) {
        g2.setColor(highlight ? new Color(90, 90, 110) : new Color(60, 60, 75));
        g2.fillRect(sx, sy, size - 2, size - 2);
        g2.setColor(highlight ? new Color(180, 160, 80) : Color.GRAY);
        g2.drawRect(sx, sy, size - 2, size - 2);

        if (item == null) return;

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

    /**
     * Draws one named equipment slot. Shows the equipped item's sprite if
     * something is equipped, otherwise an empty dark slot with a label.
     *
     * @param item       the currently equipped item (Weapon, Armor, or Ring) — may be null
     * @param emptyLabel short label shown when nothing is equipped ("WPN" / "ARM" / "RNG")
     * @param accentColor border colour that identifies the slot type
     */
    private void drawEquipSlot(Graphics2D g2, int sx, int sy, int size,
                               Item item, String emptyLabel, Color accentColor) {
        // Background
        g2.setColor(item != null ? new Color(50, 55, 70) : new Color(40, 40, 50));
        g2.fillRect(sx, sy, size, size);

        // Coloured border — thicker when something is equipped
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
                g2.drawString(item.getType().substring(0, 1).toUpperCase(), sx + size/2 - 4, sy + size/2 + 4);
            }
        } else {
            // Empty slot — show dim placeholder label
            g2.setColor(new Color(90, 90, 90));
            g2.setFont(new Font("Monospaced", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyLabel,
                    sx + (size - fm.stringWidth(emptyLabel)) / 2,
                    sy + size / 2 + 4);
        }
    }

    private void drawHudButtons(Graphics2D g2, int x) {
        int btnW  = 160;
        int btnH  = 36;
        int btnX  = x + (HUD_WIDTH - btnW) / 2;
        int btnY  = GameConfig.MAP_PIXEL_HEIGHT - btnH - 120;
        saveBtnBounds = new Rectangle(btnX, btnY, btnW, btnH);

        drawHudBtn(g2, "SAVE GAME", btnX, btnY, btnW, btnH, saveBtnHovered);

        int mmY = btnY - btnH - 8;
        mainMenuBtnBounds = new Rectangle(btnX, mmY, btnW, btnH);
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

    // ── Stat bar helper ───────────────────────────────────────────────────────

    /**
     * Draws a labelled stat bar in the HUD.
     * @param emptyColor  color of the depleted portion (background)
     * @param fillColor   color of the filled portion
     * @param label       2-3 char label drawn to the left (e.g. "HP", "EN")
     */
    private void drawStatBar(Graphics2D g2, int x, int y, int w, int h,
                             int current, int max,
                             Color emptyColor, Color fillColor, String label) {
        // Label
        g2.setFont(new Font("Monospaced", Font.BOLD, 10));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString(label, x, y + h - 1);

        int barX = x + 22;
        int barW = w - 22;
        double ratio = max > 0 ? Math.min(1.0, (double) current / max) : 0;

        // Background (empty portion)
        g2.setColor(emptyColor);
        g2.fillRoundRect(barX, y, barW, h, 4, 4);

        // Filled portion
        g2.setColor(fillColor);
        g2.fillRoundRect(barX, y, (int)(barW * ratio), h, 4, 4);

        // Thin border
        g2.setColor(new Color(0, 0, 0, 120));
        g2.drawRoundRect(barX, y, barW, h, 4, 4);

        // Value text inside bar
        g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
        g2.setColor(Color.WHITE);
        String val = current + "/" + max;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(val, barX + (barW - fm.stringWidth(val)) / 2, y + h - 1);
    }

    // ── Sprite / color helpers ─────────────────────────────────────────────────

    private BufferedImage getItemSprite(String type) {
        if (type == null) return null;
        return switch (type) {
            case "key"    -> SpriteRegistry.KEY;
            case "potion" -> SpriteRegistry.POTION_RED;
            case "scroll" -> SpriteRegistry.SCROLL;
            case "sword"  -> SpriteRegistry.SWORD;
            case "bow"    -> SpriteRegistry.BOW;
            case "gem"    -> SpriteRegistry.GEM;
            case "ring"   -> SpriteRegistry.RING;
            case "armor"  -> SpriteRegistry.SWORD_FANCY;   // best placeholder until armor sprite exists
            case "food"   -> SpriteRegistry.FOOD_BAG;
            default       -> null;
        };
    }

    private Color itemColor(String type) {
        if (type == null) return Color.GRAY;
        return switch (type) {
            case "potion" -> new Color(200, 50, 50);
            case "sword"  -> new Color(180, 180, 220);
            case "bow"    -> new Color(180, 130, 60);
            case "scroll" -> new Color(140, 80, 200);
            case "key"    -> new Color(220, 200, 60);
            case "gem"    -> new Color(60, 200, 200);
            case "ring"   -> new Color(200, 160, 60);
            case "armor"  -> new Color(100, 150, 200);
            case "food"   -> new Color(180, 120, 60);
            default       -> new Color(80, 200, 100);
        };
    }

    /** Glow color drawn under each item on the ground (slightly different from itemColor). */
    private Color itemGlowColor(String type) {
        if (type == null) return new Color(255, 255, 255);
        return switch (type) {
            case "potion" -> new Color(220, 60,  60);
            case "sword"  -> new Color(160, 160, 255);
            case "bow"    -> new Color(200, 140, 60);
            case "scroll" -> new Color(160, 80,  230);
            case "key"    -> new Color(255, 220, 50);
            case "gem"    -> new Color(50,  220, 220);
            case "ring"   -> new Color(220, 170, 50);
            case "armor"  -> new Color(100, 160, 220);
            case "food"   -> new Color(200, 130, 60);
            default       -> new Color(100, 220, 120);
        };
    }

    // ── Input handling ────────────────────────────────────────────────────────

    @Override public void keyPressed(KeyEvent e)  { gameManager.keyPressed(e.getKeyCode()); }
    @Override public void keyReleased(KeyEvent e) { gameManager.keyReleased(e.getKeyCode()); }
    @Override public void keyTyped(KeyEvent e)    { }

    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();

        if (saveBtnBounds != null && saveBtnBounds.contains(mx, my)) { showSaveDialog(); return; }
        if (mainMenuBtnBounds != null && mainMenuBtnBounds.contains(mx, my)) { goToMainMenu(); return; }

        ClickResult result;
        if (mx < GameConfig.MAP_PIXEL_WIDTH) {
            result = gameManager.mouseClicked(mx, my);
        } else {
            int hudX    = mx - GameConfig.MAP_PIXEL_WIDTH;
            int slotSz  = 40;
            int col     = (hudX - 10) / slotSz;
            int row     = (my - 175) / slotSz;
            if (col < 0 || col >= 4 || row < 0 || row >= 2) return;
            result = gameManager.inventoryItemClicked(row * 4 + col);
        }

        if (!result.isValid()) return;

        if (result.getTarget() instanceof Character) {
            autoExecuteFirstAction(result.getTarget(), result.getActions());
        } else {
            showActionMenu(mx, my, result.getTarget(), result.getActions());
        }

        requestFocusInWindow();
    }

    /**
     * For Character targets — execute first available action directly
     * and trigger visual feedback (hit flash, damage number, attack animation).
     */
    private void autoExecuteFirstAction(Targetable target, List<Action> actions) {
        if (actions == null || actions.isEmpty()) return;
        Action      action = actions.get(0);
        World       world  = gameManager.getPlayManager();
        Hero        hero   = gameManager.getPlayManager().getHero();
        ActionContext ctx  = new ActionContext(target, hero, world);

        if (!action.canExecute(ctx)) return;

        int hpBefore = (target instanceof Character c) ? c.getStats().getHp() : 0;
        action.execute(ctx);

        if (target instanceof Enemy enemy) {
            int damage = hpBefore - Math.max(0, enemy.getStats().getHp());
            anim.registerHit(enemy);
            if (damage > 0) {
                anim.spawnDamageNumber(
                        (int) enemy.getX(),
                        (int) enemy.getY() - GameConfig.TILE_SIZE / 2,
                        "-" + damage);
            }

            domain.gameobjects.Weapon equipped = hero.getEquippedWeapon();
            boolean isBow = equipped != null && "bow".equals(equipped.getType());

            if (isBow) {
                // Arrow projectile — travels visually to the target
                anim.spawnProjectile(
                        hero.getX(), hero.getY(),
                        enemy.getX(), enemy.getY(),
                        520,   // pixels/sec
                        800,   // lifetime ms
                        SpriteRegistry.BOW,
                        new Color(220, 180, 60),
                        18);
            } else {
                // Melee slash arc
                anim.startAttack(hero.getX(), hero.getY(), enemy.getX(), enemy.getY());
            }
        }
        repaint();
        requestFocusInWindow();
    }

    private void showActionMenu(int x, int y, Targetable target, List<Action> actions) {
        JPopupMenu menu  = new JPopupMenu();
        World      world = gameManager.getPlayManager();
        Hero       hero  = gameManager.getPlayManager().getHero();

        for (Action action : actions) {
            ActionContext ctx     = new ActionContext(target, hero, world);
            boolean       enabled = action.canExecute(ctx);

            String label = action.getActionName();
            if (target instanceof GameObject go) label = label + " " + go.getName();
            if (!enabled) label = label + " [can't]";

            JMenuItem item = new JMenuItem(label);
            item.setEnabled(enabled);
            item.addActionListener(ev -> { action.execute(ctx); repaint(); });
            menu.add(item);
        }
        menu.show(this, x, y);
    }

    @Override public void mousePressed(MouseEvent e)  { }
    @Override public void mouseReleased(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e)  { }
    @Override public void mouseExited(MouseEvent e)   { }

    @Override
    public void mouseMoved(MouseEvent e) {
        boolean wasSave = saveBtnHovered;
        boolean wasMenu = mainMenuBtnHovered;
        saveBtnHovered     = saveBtnBounds     != null && saveBtnBounds.contains(e.getX(), e.getY());
        mainMenuBtnHovered = mainMenuBtnBounds != null && mainMenuBtnBounds.contains(e.getX(), e.getY());
        if (saveBtnHovered != wasSave || mainMenuBtnHovered != wasMenu) repaint();
    }

    @Override public void mouseDragged(MouseEvent e) { }
}
