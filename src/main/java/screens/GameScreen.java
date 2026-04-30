package screens;

import domain.*;
import domain.Action;
import domain.ShadowClone;
import interfaces.GameListener;
import interfaces.GameState;
import interfaces.Screen;
import technical.GameConfig;
import controller.GameManager;


import javax.swing.*;
import java.util.List;
import java.awt.*;
import java.awt.event.*;


public class GameScreen extends JPanel implements GameListener, KeyListener, MouseListener, Screen {
    
    private Rectangle saveBtnBounds;
    private boolean saveBtnHovered = false;

    private static final int HUD_WIDTH = 200;

    private GameManager gameManager = GameManager.getInstance();
    private GameState currentState;

    public GameScreen() {
        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH + HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        setLayout(null);          // ← needed for absolute positioning
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);
        buildHUDPanel();        // ← add this
    }

    private void buildHUDPanel() {
        // A Swing panel that sits on top of the HUD area
        JPanel hudPanel = new JPanel();
        hudPanel.setPreferredSize(new Dimension(HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        hudPanel.setOpaque(false);     // let paintComponent draw the dark HUD behind it
        hudPanel.setLayout(new BorderLayout());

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

        // Wrap in a panel with padding so it sits neatly at the bottom
        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrapper.setOpaque(false);
        btnWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        btnWrapper.add(saveBtn);

        hudPanel.add(btnWrapper, BorderLayout.SOUTH);

        // Pin the whole HUD panel to the right side of GameScreen
        add(hudPanel, BorderLayout.EAST);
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
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String saveName = nameField.getText().trim();
            if (!saveName.isBlank()) {
                gameManager.saveGame(saveName);
                JOptionPane.showMessageDialog(
                    this,
                    "Saved as \"" + saveName + "\"",
                    "Game Saved",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }

        // Resume and re-grab focus
        gameManager.resumeGame();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override
    public void onEnter() {
        GameManager.getInstance().setGameListener(this);

        if (!GameManager.getInstance().isLoadedGame()) {
            GameManager.getInstance().startGame(); // new game only
        }
        // if loaded game, loop is already running from loadGame()

        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    @Override
    public void onExit() {
        //GameManager.getInstance().pauseGame();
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
                        g2.setColor(new Color(180, 130, 50));
                        g2.fillRect(px + m, py + m, s, s);

                    } else if (obj instanceof Item && "scroll".equals(obj.getType())) {
                        g2.setColor(new Color(140, 60, 220));
                        g2.fillOval(px + m, py + m, s, s);
                    } else if (obj instanceof Item) {
                        g2.setColor(new Color(50, 200, 80));
                        g2.fillOval(px + m, py + m, s, s);

                    }
                }
            }
        }

        if (hero != null) {
            int drawX = (int) hero.getX() - GameConfig.TILE_SIZE / 2;
            int drawY = (int) hero.getY() - GameConfig.TILE_SIZE / 2;
            g2.setColor(new Color(50, 120, 220));
            g2.fillOval(drawX, drawY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        }

        ShadowClone shadowClone = currentState.getShadowClone();
        if (shadowClone != null && !shadowClone.isExpired()) {
            int scX = (int) shadowClone.getX() - GameConfig.TILE_SIZE / 2;
            int scY = (int) shadowClone.getY() - GameConfig.TILE_SIZE / 2;
            g2.setColor(new Color(140, 90, 220));
            g2.fillOval(scX, scY, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        }

        List<Enemy> enemies = currentState.getEnemies();
        if (enemies != null) {
            for (Enemy enemy : enemies) {
                int ex = (int) enemy.getX() - GameConfig.TILE_SIZE / 2;
                int ey = (int) enemy.getY() - GameConfig.TILE_SIZE / 2;
                g2.setColor(new Color(200, 50, 50));
                g2.fillOval(ex, ey, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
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
        g2.drawString("HP:     " + stats.getHp(),     x + 10, 50);
        g2.drawString("MANA:   " + stats.getMana(),   x + 10, 70);
        g2.drawString("ENERGY: " + stats.getEnergy(), x + 10, 90);
        g2.drawString("STR:    " + stats.getStr(),    x + 10, 110);
        g2.drawString("DEF:    " + stats.getDef(),    x + 10, 130);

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
                    g2.setColor(new Color(80, 200, 100));
                    g2.fillOval(sx + 8, sy + 8, slotSize - 18, slotSize - 18);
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

        // Check if click is on map or inventory
        if (x < GameConfig.MAP_PIXEL_WIDTH) {
            // Map click
            List<Action> actions = gameManager.mouseClicked(x, y);
            if (actions != null && !actions.isEmpty()) {
                showActionMenu(x, y, actions);
            }
        } else {
            // Inventory click
            int hudX = x - GameConfig.MAP_PIXEL_WIDTH;
            int slotSize = 40;
            int startX = 10;
            int startY = 175;

            int col = (hudX - startX) / slotSize;
            int row = (y - startY) / slotSize;

            if (col >= 0 && col < 4 && row >= 0 && row < 2) {
                int index = row * 4 + col;
                List<Action> actions = gameManager.inventoryItemClicked(index);
                if (actions != null && !actions.isEmpty()) {
                    showActionMenu(x, y, actions);
                }
            }
        }
    }

    private void showActionMenu(int x, int y, List<Action> actions) {
        JPopupMenu menu = new JPopupMenu();

        for (Action action : actions) {
            JMenuItem item = new JMenuItem(action.getActionName());
            item.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int tileX = Map.pixelToTile(x);
                    int tileY = Map.pixelToTile(y);
                    action.execute(tileX, tileY, gameManager);
                    repaint(); // Refresh UI after action
                }
            });
            menu.add(item);
        }

        menu.show(this, x, y);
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
}