package UI.Screens;

import domain.action.Action;
import domain.action.ActionContext;
import domain.action.ClickResult;
import domain.character.Hero;
import domain.character.Character;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import UI.interfaces.GameListener;
import UI.interfaces.Screen;
import UI.managers.AnimationManager;
import UI.managers.ScreenManager;
import UI.registeries.SpriteRegistry;
import UI.renderers.GameRenderer;
import UI.renderers.HitboxRenderers;
import domain.world.GameState;
import domain.world.Targetable;
import domain.world.World;
import config.GameConfig;
import controller.GameManager;
import controller.PlayManager;

import javax.swing.*;

import java.util.List;
import java.awt.*;
import java.awt.event.*;

public class GameScreen extends JPanel
        implements GameListener, KeyListener, MouseListener, MouseMotionListener, Screen {

    private final Rectangle saveBtnBounds = new Rectangle();
    private final Rectangle mainMenuBtnBounds = new Rectangle();
    private boolean saveBtnHovered = false;
    private boolean mainMenuBtnHovered = false;

    private GameManager gameManager;
    private ScreenManager screenManager;
    private GameState currentState;

    private final AnimationManager anim = new AnimationManager();
    private final GameRenderer renderer = new GameRenderer(anim);

    // Screen shake
    private long shakeStartTime = 0;
    private final java.util.Random shakeRandom = new java.util.Random();

    public GameScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager = gameManager;

        SpriteRegistry.init();
        HitboxRenderers.installDefaults();

        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH + GameConfig.HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));
        setFocusable(true);
        addMouseListener(this);
        addMouseMotionListener(this);
        registerKeyBindings();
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

    @Override
    public void onExit() {
    }

    @Override
    public void onRepaint(GameState state) {
        this.currentState = state;
        repaint();
    }

    // ── Painting ──────────────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (currentState == null)
            return;

        Graphics2D g2 = (Graphics2D) g;
        Hero hero = currentState.getHero();
        if (currentState.getMap() == null)
            return;

        anim.tick();

        // Screen shake
        java.awt.geom.AffineTransform baseTransform = g2.getTransform();
        long shakeAge = System.currentTimeMillis() - shakeStartTime;
        if (shakeAge < GameConfig.HURT_SHAKE_DURATION_MS) {
            float shakeFade = 1f - (float) shakeAge / GameConfig.HURT_SHAKE_DURATION_MS;
            int dx = (int) ((shakeRandom.nextInt(GameConfig.HURT_SHAKE_INTENSITY * 2 + 1)
                    - GameConfig.HURT_SHAKE_INTENSITY) * shakeFade);
            int dy = (int) ((shakeRandom.nextInt(
                    GameConfig.HURT_SHAKE_INTENSITY * 2 + 1) - GameConfig.HURT_SHAKE_INTENSITY) * shakeFade);
            g2.translate(dx, dy);
        }

        renderer.renderWorld(g2, currentState);
        renderer.renderOverlays(g2, getWidth(), getHeight());

        g2.setTransform(baseTransform);

        renderer.renderVignette(g2);
        renderer.renderHUD(g2, hero,
                GameConfig.HUD_WIDTH, saveBtnBounds, saveBtnHovered,
                mainMenuBtnBounds, mainMenuBtnHovered);
    }

    // ── Screen shake trigger ─────────────────────────────────────────────────

    /** Call this whenever the hero takes damage to start the shake. */
    public void triggerScreenShake() {
        shakeStartTime = System.currentTimeMillis();
    }

    // ── Key bindings (WHEN_IN_FOCUSED_WINDOW so mouse clicks never break movement)
    // ──

    private void registerKeyBindings() {
        int[] keys = {
                KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D,
                KeyEvent.VK_UP, KeyEvent.VK_LEFT, KeyEvent.VK_DOWN, KeyEvent.VK_RIGHT,
                KeyEvent.VK_E, KeyEvent.VK_SPACE, KeyEvent.VK_ESCAPE
        };

        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        for (int key : keys) {
            String pressName = "press_" + key;
            String releaseName = "release_" + key;

            im.put(KeyStroke.getKeyStroke(key, 0, false), pressName);
            im.put(KeyStroke.getKeyStroke(key, 0, true), releaseName);

            final int k = key;
            am.put(pressName, new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    gameManager.keyPressed(k);
                }
            });
            am.put(releaseName, new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    gameManager.keyReleased(k);
                }
            });
        }
    }

    // ── Input handling ────────────────────────────────────────────────────────

    // KeyListener stubs — kept because GameScreen implements the interface;
    // actual key routing is done via registerKeyBindings() above.
    @Override
    public void keyPressed(KeyEvent e) {
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {

        int mx = e.getX();
        int my = e.getY();

        if (saveBtnBounds != null && saveBtnBounds.contains(mx, my)) {
            showSaveDialog();
            return;
        }
        if (mainMenuBtnBounds != null && mainMenuBtnBounds.contains(mx, my)) {
            goToMainMenu();
            return;
        }

        // HUD click — inventory slot
        if (mx >= GameConfig.MAP_PIXEL_WIDTH) {
            int hudX = mx - GameConfig.MAP_PIXEL_WIDTH;
            int slotSz = 40;
            int col = (hudX - 10) / slotSz;
            int row = (my - 170) / slotSz;
            if (col >= 0 && col < 4 && row >= 0 && row < 2) {
                ClickResult inv = gameManager.inventoryItemClicked(row * 4 + col);
                if (inv.isValid())
                    showActionMenu(mx, my, inv.getTarget(), inv.getActions());
            }
            requestFocusInWindow();
            return;
        }

        // Map click — resolve target first, attack only if no item under cursor.
        ClickResult result = gameManager.mouseClicked(mx, my);
        if (result.isValid() && !(result.getTarget() instanceof Character)) {
            showActionMenu(mx, my, result.getTarget(), result.getActions());
        } else {
            gameManager.getPlayManager().heroAttackToward(mx, my);
        }

        requestFocusInWindow();
    }

    private void showActionMenu(int x, int y, Targetable target, List<Action> actions) {
        JPopupMenu menu = new JPopupMenu();
        World world = gameManager.getPlayManager();
        Hero hero = gameManager.getPlayManager().getHero();

        for (Action action : actions) {
            ActionContext ctx = new ActionContext(target, hero, world);
            boolean enabled = action.canExecute(ctx);

            String label = action.getActionName();

            if (target instanceof Chest chest && chest.getLockId() == null && action.getActionName().equals("unlock"))
                continue;

            if (target instanceof GameObject go)
                label = label + " " + go.getName();
            if (!enabled) {
                // Show a specific message when a locked chest needs a key
                if (target instanceof Chest chest && chest.isLocked()
                        && action.getActionName().equals("open")) {
                    label = "open chest [locked — need key: " + chest.getLockId() + "]";
                }
            }

            JMenuItem item = new JMenuItem(label);
            item.setEnabled(enabled);

            item.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    action.execute(ctx);

                    // If the action just opened a chest, show the chest UI
                    if (ctx.getTarget() instanceof Chest chest && chest.isOpen()) {
                        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(GameScreen.this);
                        gameManager.pauseGame();
                        ChestDialog dialog = new ChestDialog(frame, chest, hero, world);
                        dialog.setVisible(true); // blocks here (modal) until closed
                        gameManager.resumeGame();
                        SwingUtilities.invokeLater(GameScreen.this::requestFocusInWindow);
                    }

                    repaint();
                }
            });

            menu.add(item);
        }
        menu.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
            }

            @Override
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                requestFocusInWindow();
            }

            @Override
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
                requestFocusInWindow();
            }
        });
        menu.show(this, x, y);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        // No-op. We handle clicks in mousePressed so that the game still
        // responds when the player is holding movement keys (Swing only
        // fires mouseClicked when press and release happen at the same
        // point without motion in between).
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
        boolean wasSave = saveBtnHovered;
        boolean wasMenu = mainMenuBtnHovered;
        saveBtnHovered = saveBtnBounds != null && saveBtnBounds.contains(e.getX(), e.getY());
        mainMenuBtnHovered = mainMenuBtnBounds != null && mainMenuBtnBounds.contains(e.getX(), e.getY());
        if (saveBtnHovered != wasSave || mainMenuBtnHovered != wasMenu)
            repaint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
    }
}
