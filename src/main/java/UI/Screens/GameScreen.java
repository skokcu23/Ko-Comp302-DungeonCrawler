package UI.Screens;
import java.awt.image.BufferedImage;
import domain.action.Action;
import domain.action.ActionContext;
import domain.action.ClickResult;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.Stats;
import domain.character.enemy.Enemy;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.gameobjects.Obstacle;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;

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


    // Animation
    private int animationFrame = 0;
    private long lastAnimationTime = System.currentTimeMillis();
    private static final int ANIMATION_INTERVAL = 120;

    // Hit flash: enemy -> time they were last hit
    private final HashMap<Enemy, Long> hitFlashMap = new HashMap<>();
    private static final long HIT_FLASH_DURATION_MS = 200;

    // Damage numbers: [x, y, text, spawnTime]
    private static class DamageNumber {
        int x, y;
        String text;
        long spawnTime;
        DamageNumber(int x, int y, String text) {
            this.x = x; this.y = y; this.text = text;
            this.spawnTime = System.currentTimeMillis();
        }
    }
    private final ArrayList<DamageNumber> damageNumbers = new ArrayList<>();

    // Attack animation
    private boolean isAttacking = false;
    private long attackStartTime = 0;
    private double attackAngle = 0;
    private double attackOriginX, attackOriginY;
    private static final long ATTACK_ANIM_DURATION_MS = 250;

    public GameScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager = gameManager;

        SpriteRegistry.init();

        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH + HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        setLayout(null); // ← needed for absolute positioning
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        buildHUDPanel(); // ← add this
    }

    private void buildHUDPanel() {
        // A Swing panel that sits on top of the HUD area
        JPanel hudPanel = new JPanel();
        hudPanel.setPreferredSize(new Dimension(HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        hudPanel.setOpaque(false); // let paintComponent draw the dark HUD behind it
        hudPanel.setLayout(new BorderLayout());

        // Main Menu button
        JButton mainMenuBtn = new JButton("MAIN MENU");
        mainMenuBtn.setFont(new Font("Monospaced", Font.BOLD, 12));
        mainMenuBtn.setBackground(new Color(60, 60, 75));
        mainMenuBtn.setForeground(new Color(220, 215, 200));
        mainMenuBtn.setFocusPainted(false);
        mainMenuBtn.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 120), 1));
        mainMenuBtn.setOpaque(true);
        mainMenuBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mainMenuBtn.setPreferredSize(new Dimension(HUD_WIDTH - 20, 36));

        mainMenuBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                mainMenuBtn.setBackground(new Color(80, 80, 100));
            }

            public void mouseExited(MouseEvent e) {
                mainMenuBtn.setBackground(new Color(60, 60, 75));
            }
        });
        mainMenuBtn.addActionListener(e -> goToMainMenu());

        // Save button pinned to bottom of HUD
        JButton saveBtn = new JButton("SAVE GAME");
        saveBtn.setFont(new Font("Monospaced", Font.BOLD, 12));
        saveBtn.setBackground(new Color(60, 60, 75));
        saveBtn.setForeground(new Color(220, 215, 200));
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 120), 1));
        saveBtn.setOpaque(true);
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.setPreferredSize(new Dimension(HUD_WIDTH - 20, 36));

        saveBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                saveBtn.setBackground(new Color(80, 80, 100));
            }

            public void mouseExited(MouseEvent e) {
                saveBtn.setBackground(new Color(60, 60, 75));
            }
        });
        saveBtn.addActionListener(e -> showSaveDialog());

        // Wrap both buttons in a panel pinned to the bottom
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

        // Pin the whole HUD panel to the right side of GameScreen
        add(hudPanel, BorderLayout.EAST);
    }

    private void goToMainMenu() {
        gameManager.pauseGame();
        screenManager.showScreen(ScreenManager.ScreenType.MAIN_MENU);
    }

    private void showSaveDialog() {
        // Pause key input while dialog is open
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
                JOptionPane.showMessageDialog(
                        this,
                        "Saved as \"" + saveName + "\"",
                        "Game Saved",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        }

        // Resume and re-grab focus
        gameManager.resumeGame();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override
    public void onEnter() {
        gameManager.setGameListener(this);

        if (!gameManager.isSessionInitialized()) {
            gameManager.startGame();
        }
        // if loaded game, loop is already running from loadGame()

        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    @Override
    public void onExit() {
        // GameManager.getInstance().pauseGame();
    }

    @Override
    public void onRepaint(GameState state) {
        this.currentState = state;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentState == null)
            return;

        Graphics2D g2 = (Graphics2D) g;
        Map map = currentState.getMap();
        Hero hero = currentState.getHero();
        if (map == null)
            return;

        GameObject[][] grid = map.getGrid();
        for (int tx = 0; tx < map.getWidth(); tx++) {
            for (int ty = 0; ty < map.getHeight(); ty++) {
                int px = tx * GameConfig.TILE_SIZE;
                int py = ty * GameConfig.TILE_SIZE;

                g2.setColor(new Color(220, 215, 200));
                g2.fillRect(px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);

                GameObject obj = grid[tx][ty];
                if (obj != null) {
                    int m = 2;
                    int s = GameConfig.TILE_SIZE - m * 2;

                    if (obj instanceof Obstacle) {
                        g2.setColor(new Color(60, 60, 60));
                        g2.fillRect(px + m, py + m, s, s);
                    } else if (obj instanceof Chest) {
                        BufferedImage chestSprite = SpriteRegistry.CHEST;
                        if (chestSprite != null) {
                            g2.drawImage(chestSprite, px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                        } else {
                            g2.setColor(new Color(180, 130, 50));
                            g2.fillRect(px + m, py + m, s, s);
                        }
                    } else if (obj instanceof Item item) {
                        BufferedImage itemSprite = getItemSprite(item.getType());
                        if (itemSprite != null) {
                            g2.drawImage(itemSprite, px, py, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                        } else {
                            g2.setColor(new Color(50, 200, 80));
                            g2.fillOval(px + m, py + m, s, s);
                        }
                    }
                }
            }
        }
        long now = System.currentTimeMillis();
        
        if (now - lastAnimationTime >= ANIMATION_INTERVAL) {
            animationFrame = (animationFrame + 1) % 4; 
            lastAnimationTime = now;
        }
        if (hero != null) {
            int drawX = (int) hero.getX() - GameConfig.TILE_SIZE / 2;
            int drawY = (int) hero.getY() - GameConfig.TILE_SIZE / 2;
            if (SpriteRegistry.HERO != null) {
                g2.drawImage(SpriteRegistry.HERO[animationFrame], drawX, drawY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
            } else {
                g2.setColor(new Color(50, 120, 220));
                g2.fillOval(drawX, drawY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
            }

            // Attack animation — slash from top to bottom at target
            if (isAttacking && SpriteRegistry.SWORD != null) {
                long age = System.currentTimeMillis() - attackStartTime;
                if (age > ATTACK_ANIM_DURATION_MS) {
                    isAttacking = false;
                } else {
                    double progress = (double) age / ATTACK_ANIM_DURATION_MS;
                    // ease-in-out: slow start, fast middle, slow end
                    double eased = progress < 0.5
                            ? 2 * progress * progress
                            : 1 - Math.pow(-2 * progress + 2, 2) / 2;

                    double reach = GameConfig.TILE_SIZE * 1.2;
                    int wx = (int)(attackOriginX + Math.cos(attackAngle) * reach);
                    int wy = (int)(attackOriginY + Math.sin(attackAngle) * reach);

                    // Draw arc trail — 5 ghost positions behind the sword
                    for (int t = 5; t >= 1; t--) {
                        double pastProgress = Math.max(0, eased - t * 0.08);
                        double pastAngle = attackAngle + (-Math.PI / 2 + pastProgress * Math.PI);
                        float alpha = (5 - t) / 12.0f;
                        Composite prevComp = g2.getComposite();
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                        AffineTransform trailTx = g2.getTransform();
                        g2.translate(wx, wy);
                        g2.rotate(pastAngle + Math.PI / 4);
                        g2.drawImage(SpriteRegistry.SWORD, -12, -12, 24, 24, null);
                        g2.setTransform(trailTx);
                        g2.setComposite(prevComp);
                    }

                    // Draw main sword at current slash angle — bigger at peak
                    double slashAngle = attackAngle + (-Math.PI / 2 + eased * Math.PI);
                    int size = (int)(20 + 10 * Math.sin(eased * Math.PI)); // grows then shrinks
                    AffineTransform old = g2.getTransform();
                    g2.translate(wx, wy);
                    g2.rotate(slashAngle + Math.PI / 4);
                    g2.drawImage(SpriteRegistry.SWORD, -size / 2, -size / 2, size, size, null);
                    g2.setTransform(old);
                }
            }
        }

        List<Enemy> enemies = currentState.getEnemies();
        if (enemies != null) {
            for (Enemy enemy : enemies) {
                int ex = (int) enemy.getX() - GameConfig.TILE_SIZE / 2;
                int ey = (int) enemy.getY() - GameConfig.TILE_SIZE / 2;

                // Hit flash — tint red for HIT_FLASH_DURATION_MS after taking damage
                boolean flashing = hitFlashMap.containsKey(enemy) &&
                        System.currentTimeMillis() - hitFlashMap.get(enemy) < HIT_FLASH_DURATION_MS;

                BufferedImage enemySprite = "sorcerer".equals(enemy.getType())
                        ? SpriteRegistry.SORCERER[animationFrame] : SpriteRegistry.KNIGHT[animationFrame];
                if (enemySprite != null) {
                    if (flashing) {
                        // Draw sprite then overlay a semi-transparent red
                        g2.drawImage(enemySprite, ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                        Composite original = g2.getComposite();
                        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                        g2.setColor(new Color(255, 0, 0));
                        g2.fillRect(ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
                        g2.setComposite(original);
                    } else {
                        g2.drawImage(enemySprite, ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                    }
                } else {
                    g2.setColor(flashing ? new Color(255, 80, 80) : new Color(200, 50, 50));
                    g2.fillOval(ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
                }

                // HP bar above enemy
                int maxHp = 20; // default; sorcerer has 10 but we don't store maxHp yet
                int currentHp = Math.max(0, enemy.getStats().getHp());
                int barWidth = GameConfig.TILE_SIZE;
                int barHeight = 4;
                int barX = ex;
                int barY = ey - 6;
                g2.setColor(new Color(80, 0, 0));
                g2.fillRect(barX, barY, barWidth, barHeight);
                g2.setColor(new Color(50, 200, 50));
                g2.fillRect(barX, barY, (int)(barWidth * Math.min(1.0, (double) currentHp / maxHp)), barHeight);
            }
        }

        // Damage numbers — draw and expire
        long nowMs = System.currentTimeMillis();
        Iterator<DamageNumber> iter = damageNumbers.iterator();
        while (iter.hasNext()) {
            DamageNumber dn = iter.next();
            long age = nowMs - dn.spawnTime;
            if (age > 800) { iter.remove(); continue; }
            float alpha = 1.0f - (age / 800.0f);
            int floatY = dn.y - (int)(age / 20); // float upward
            Composite original = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor(new Color(255, 80, 80));
            g2.setFont(new Font("Monospaced", Font.BOLD, 14));
            g2.drawString(dn.text, dn.x, floatY);
            g2.setComposite(original);
        }

        List<ShadowClone> clones = currentState.getClones();
        if (clones != null) {
            for (ShadowClone clone : clones) {
                int cx = (int) clone.getX() - GameConfig.TILE_SIZE / 2;
                int cy = (int) clone.getY() - GameConfig.TILE_SIZE / 2;
                if (SpriteRegistry.HERO != null) {
                    Composite original = g2.getComposite();
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
                    g2.drawImage(SpriteRegistry.HERO[animationFrame], cx, cy, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE, null);
                    g2.setComposite(original);
                } else {
                    g2.setColor(new Color(50, 120, 220, 140));
                    g2.fillOval(cx, cy, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
                }
            }
        }

        drawHUD(g2, hero);
    }

    private void drawHUD(Graphics2D g2, Hero hero) {
        int x = GameConfig.MAP_PIXEL_WIDTH;
        g2.setColor(new Color(30, 30, 30));
        g2.fillRect(x, 0, HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT);

        if (hero == null)
            return;

        // Stats Section
        Stats stats = hero.getStats();
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.drawString("STATS", x + 10, 25);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString("HP:     " + stats.getHp(), x + 10, 50);
        g2.drawString("MANA:   " + stats.getMana(), x + 10, 70);
        g2.drawString("ENERGY: " + stats.getEnergy(), x + 10, 90);
        g2.drawString("STR:    " + stats.getStr(), x + 10, 110);
        g2.drawString("DEF:    " + stats.getDef(), x + 10, 130);

        // Inventory
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.drawString("INVENTORY", x + 10, 165);

        Inventory inv = hero.getInventory();
        int slotSize = 40;
        int startX = x + 10;
        int startY = 175;

        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 4; col++) {
                int idx = row * 4 + col;
                int sx = startX + col * slotSize;
                int sy = startY + row * slotSize;

                g2.setColor(new Color(60, 60, 75));
                g2.fillRect(sx, sy, slotSize - 2, slotSize - 2);
                g2.setColor(Color.GRAY);
                g2.drawRect(sx, sy, slotSize - 2, slotSize - 2);

                Item item = inv.getItem(idx);
                if (item != null) {
                    BufferedImage itemSprite = getItemSprite(item.getType());
                    if (itemSprite != null) {
                        g2.drawImage(itemSprite, sx + 4, sy + 4, slotSize - 10, slotSize - 10, null);
                    } else {
                        g2.setColor(new Color(80, 200, 100));
                        g2.fillOval(sx + 8, sy + 8, slotSize - 18, slotSize - 18);
                    }
                }
            }
        }

        int btnW = 160;
        int btnH = 36;
        int btnX = x + (HUD_WIDTH - btnW) / 2;
        int btnY = GameConfig.MAP_PIXEL_HEIGHT - btnH - 120;
        saveBtnBounds = new Rectangle(btnX, btnY, btnW, btnH);

        g2.setColor(saveBtnHovered ? new Color(80, 80, 100) : new Color(60, 60, 75));
        g2.fillRect(btnX, btnY, btnW, btnH);
        g2.setColor(new Color(100, 100, 120));
        g2.drawRect(btnX, btnY, btnW, btnH);

        g2.setColor(new Color(220, 215, 200));
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        String label = "SAVE GAME";
        int textX = btnX + (btnW - fm.stringWidth(label)) / 2;
        int textY = btnY + (btnH + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(label, textX, textY);

        // Main Menu button (above Save)
        int mmBtnY = btnY - btnH - 8;
        mainMenuBtnBounds = new Rectangle(btnX, mmBtnY, btnW, btnH);

        g2.setColor(mainMenuBtnHovered ? new Color(80, 80, 100) : new Color(60, 60, 75));
        g2.fillRect(btnX, mmBtnY, btnW, btnH);
        g2.setColor(new Color(100, 100, 120));
        g2.drawRect(btnX, mmBtnY, btnW, btnH);

        g2.setColor(new Color(220, 215, 200));
        g2.setFont(new Font("Monospaced", Font.BOLD, 13));
        FontMetrics mmFm = g2.getFontMetrics();
        String mmLabel = "MAIN MENU";
        int mmTextX = btnX + (btnW - mmFm.stringWidth(mmLabel)) / 2;
        int mmTextY = mmBtnY + (btnH + mmFm.getAscent() - mmFm.getDescent()) / 2;
        g2.drawString(mmLabel, mmTextX, mmTextY);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        gameManager.keyPressed(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        gameManager.keyReleased(e.getKeyCode());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        if (saveBtnBounds != null && saveBtnBounds.contains(x, y)) {
            showSaveDialog();
            return;
        }

        if (mainMenuBtnBounds != null && mainMenuBtnBounds.contains(x, y)) {
            goToMainMenu();
            return;
        }

        ClickResult result;
        if (x < GameConfig.MAP_PIXEL_WIDTH) {
            result = gameManager.mouseClicked(x, y);
        } else {
            int hudX = x - GameConfig.MAP_PIXEL_WIDTH;
            int slotSize = 40;
            int startX = 10;
            int startY = 175;
            int col = (hudX - startX) / slotSize;
            int row = (y - startY) / slotSize;

            if (col < 0 || col >= 4 || row < 0 || row >= 2) {
                return;
            }
            int index = row * 4 + col;
            result = gameManager.inventoryItemClicked(index);
        }

        if (!result.isValid()) {
            return;
        }

        // Characters get clicked-to-act-on (single action invoked directly).
        // Objects get a menu so the player chooses among take/eat/break/etc.
        // The asymmetry matches the mental model: characters are actors,
        // objects are things you do something to.
        if (result.getTarget() instanceof Character) {
            autoExecuteFirstAction(result.getTarget(), result.getActions());
        } else {
            showActionMenu(x, y, result.getTarget(), result.getActions());
        }

        requestFocusInWindow();
    }

    /**
     * For Character targets, skip the menu and run the first available
     * action directly. Today every clickable character has exactly one
     * action (HERO_ATTACK), so "first" is unambiguous. If characters
     * later gain multiple actions, this branch is the place to either
     * show a menu or pick a smarter default.
     */
    private void autoExecuteFirstAction(Targetable target, List<Action> actions) {
        if (actions == null || actions.isEmpty()) return;
        Action action = actions.get(0);
        World world = gameManager.getPlayManager();
        Hero hero = gameManager.getPlayManager().getHero();
        ActionContext ctx = new ActionContext(target, hero, world);

        if (action.canExecute(ctx)) {
            int hpBefore = (target instanceof Character c) ? c.getStats().getHp() : 0;
            action.execute(ctx);
            if (target instanceof Enemy enemy) {
                hitFlashMap.put(enemy, System.currentTimeMillis());
                int damage = hpBefore - Math.max(0, enemy.getStats().getHp());
                if (damage > 0) {
                    int nx = (int) enemy.getX();
                    int ny = (int) enemy.getY() - GameConfig.TILE_SIZE / 2;
                    damageNumbers.add(new DamageNumber(nx, ny, "-" + damage));
                }
                // Start attack animation toward the enemy
                isAttacking = true;
                attackStartTime = System.currentTimeMillis();
                attackOriginX = hero.getX();
                attackOriginY = hero.getY();
                attackAngle = Math.atan2(enemy.getY() - hero.getY(), enemy.getX() - hero.getX());
            }
            repaint();
        }

        requestFocusInWindow();
    }

    private void showActionMenu(int x, int y, Targetable target, List<Action> actions) {
        JPopupMenu menu = new JPopupMenu();
        World world = gameManager.getPlayManager(); // PlayManager IS the World
        Hero hero = gameManager.getPlayManager().getHero();

        for (Action action : actions) {
            ActionContext ctx = new ActionContext(target, hero, world);
            boolean enabled = action.canExecute(ctx);

            // Compose menu text. If the action can't currently execute, append
            // a hint so the player knows why it's grayed out.
            String label = action.getActionName();
            // The target's display name is on GameObject; for Character targets
            // (combat) we'd use a different name source.
            if (target instanceof GameObject) {
                label = label + " " + ((GameObject) target).getName();
            }
            if (!enabled) {
                label = label + " [can't]";
            }

            JMenuItem item = new JMenuItem(label);
            item.setEnabled(enabled);
            item.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    action.execute(ctx);
                    repaint();
                }
            });
            menu.add(item);
        }

        menu.show(this, x, y);
    }
    private BufferedImage getItemSprite(String type) {
    return switch (type) {
        case "key"    -> SpriteRegistry.KEY;
        case "potion" -> SpriteRegistry.POTION;
        case "scroll" -> SpriteRegistry.SCROLL;
        case "sword"  -> SpriteRegistry.SWORD;
        case "gem"    -> SpriteRegistry.GEM;
        default       -> null;
    };
}

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        boolean wasSaveHovered = saveBtnHovered;
        boolean wasMenuHovered = mainMenuBtnHovered;
        saveBtnHovered = saveBtnBounds != null && saveBtnBounds.contains(e.getX(), e.getY());
        mainMenuBtnHovered = mainMenuBtnBounds != null && mainMenuBtnBounds.contains(e.getX(), e.getY());
        if (saveBtnHovered != wasSaveHovered || mainMenuBtnHovered != wasMenuHovered) {
            repaint();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
    }
}