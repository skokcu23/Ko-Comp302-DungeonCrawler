package UI.Screens;

import domain.action.Action;
import domain.action.ActionContext;
import domain.action.ClickResult;
import domain.character.Hero;
import domain.character.Character;
import domain.gameobjects.GameObject;
import UI.AnimationManager;
import UI.CombatHandler;
import UI.GameListener;
import UI.GameRenderer;
import UI.SpriteRegistry;
import domain.world.GameState;
import UI.Screen;
import UI.ScreenManager;
import domain.world.Targetable;
import domain.world.World;
import config.GameConfig;
import controller.GameManager;
import javax.swing.*;
import javax.swing.KeyStroke;
import java.util.List;
import java.awt.*;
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

    private final AnimationManager anim     = new AnimationManager();
    private final GameRenderer     renderer = new GameRenderer(anim);
    private final CombatHandler    combat;

    // Screen shake
    private long shakeStartTime = 0;
    private static final long SHAKE_DURATION_MS = 250;
    private static final int  SHAKE_INTENSITY   = 4;
    private final java.util.Random shakeRandom  = new java.util.Random();

    public GameScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager   = gameManager;
        this.combat        = new CombatHandler(gameManager, anim, this::repaint);

        SpriteRegistry.init();

        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH + HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        setLayout(null);
        setFocusable(true);
        addMouseListener(this);
        addMouseMotionListener(this);
        buildHUDPanel();
        registerKeyBindings();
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
        Hero       hero = currentState.getHero();
        if (currentState.getMap() == null) return;

        anim.tick();
        combat.checkProjectileHits();

        // Screen shake
        java.awt.geom.AffineTransform baseTransform = g2.getTransform();
        long shakeAge = System.currentTimeMillis() - shakeStartTime;
        if (shakeAge < SHAKE_DURATION_MS) {
            float shakeFade = 1f - (float) shakeAge / SHAKE_DURATION_MS;
            int dx = (int)((shakeRandom.nextInt(SHAKE_INTENSITY * 2 + 1) - SHAKE_INTENSITY) * shakeFade);
            int dy = (int)((shakeRandom.nextInt(SHAKE_INTENSITY * 2 + 1) - SHAKE_INTENSITY) * shakeFade);
            g2.translate(dx, dy);
        }

        renderer.renderWorld(g2, currentState);
        renderer.renderOverlays(g2);

        g2.setTransform(baseTransform);

        renderer.renderVignette(g2);
        renderer.renderHUD(g2, hero, HUD_WIDTH, saveBtnBounds, saveBtnHovered,
                mainMenuBtnBounds, mainMenuBtnHovered);
    }

    // ── Screen shake trigger ─────────────────────────────────────────────────

    /** Call this whenever the hero takes damage to start the shake. */
    public void triggerScreenShake() {
        shakeStartTime = System.currentTimeMillis();
    }

    // ── Key bindings (WHEN_IN_FOCUSED_WINDOW so mouse clicks never break movement) ──

    private void registerKeyBindings() {
        int[] keys = {
            KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D,
            KeyEvent.VK_UP, KeyEvent.VK_LEFT, KeyEvent.VK_DOWN, KeyEvent.VK_RIGHT,
            KeyEvent.VK_E, KeyEvent.VK_SPACE, KeyEvent.VK_ESCAPE
        };

        InputMap  im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        for (int key : keys) {
            String pressName   = "press_"   + key;
            String releaseName = "release_" + key;

            im.put(KeyStroke.getKeyStroke(key, 0, false), pressName);
            im.put(KeyStroke.getKeyStroke(key, 0, true),  releaseName);

            final int k = key;
            am.put(pressName,   new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    gameManager.keyPressed(k);
                }
            });
            am.put(releaseName, new AbstractAction() {
                @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                    gameManager.keyReleased(k);
                }
            });
        }
    }

    // ── Input handling ────────────────────────────────────────────────────────

    // KeyListener stubs — kept because GameScreen implements the interface;
    // actual key routing is done via registerKeyBindings() above.
    @Override public void keyPressed(KeyEvent e)  { }
    @Override public void keyReleased(KeyEvent e) { }
    @Override public void keyTyped(KeyEvent e)    { }

    @Override
    public void mouseClicked(MouseEvent e) {
        int mx = e.getX();
        int my = e.getY();

        if (saveBtnBounds != null && saveBtnBounds.contains(mx, my)) { showSaveDialog(); return; }
        if (mainMenuBtnBounds != null && mainMenuBtnBounds.contains(mx, my)) { goToMainMenu(); return; }

        // HUD click — inventory slot
        if (mx >= GameConfig.MAP_PIXEL_WIDTH) {
            int hudX   = mx - GameConfig.MAP_PIXEL_WIDTH;
            int slotSz = 40;
            int col    = (hudX - 10) / slotSz;
            int row    = (my - 170) / slotSz;
            if (col >= 0 && col < 4 && row >= 0 && row < 2) {
                ClickResult inv = gameManager.inventoryItemClicked(row * 4 + col);
                if (inv.isValid()) showActionMenu(mx, my, inv.getTarget(), inv.getActions());
            }
            requestFocusInWindow();
            return;
        }

        // Map click — swing/shoot toward the clicked pixel, then show action menu if applicable
        combat.attackToward(mx, my);

        ClickResult result = gameManager.mouseClicked(mx, my);
        if (result.isValid() && !(result.getTarget() instanceof Character)) {
            showActionMenu(mx, my, result.getTarget(), result.getActions());
        }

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
