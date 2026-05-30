package UI.Screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import UI.interfaces.Screen;
import UI.managers.ScreenManager;
import UI.registeries.SpriteRegistry;
import config.GameConfig;
import controller.GameManager;
import controller.LevelEditor;
import domain.gameobjects.GameObject;
import domain.world.Map;

/**
 * Level editor UI. Player drops objects onto a blank map, then either
 * saves the design or hands it off to PlayManager for play-testing.
 *
 * The DesignScreen owns no domain state — all map mutations go through
 * LevelEditor. The screen tracks only UI state: which brush is active
 * and which buttons are hovered.
 */
public class DesignScreen extends JPanel implements Screen {

    private static final int WIDTH = GameConfig.MAP_PIXEL_WIDTH + GameConfig.HUD_WIDTH;
    private static final int HEIGHT = GameConfig.MAP_PIXEL_HEIGHT;

    /** The brush types available in the palette. Order is display order. */
    private static final String[] PALETTE_TYPES = {
            "wall", "column", "candle", "crate", "chest",
            "potion", "food", "key", "gem", "sword", "bow",
            "armor", "ring", "scroll", "column"
    };

    private final ScreenManager screenManager;
    private final GameManager gameManager;
    private final LevelEditor editor;

    private String activeBrush; // null = no brush selected (no placement on click)
    private MapCanvas mapCanvas;
    private JPanel palettePanel;

    public DesignScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager = gameManager;
        this.editor = gameManager.getLevelEditor();

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(20, 20, 30));
        setLayout(new BorderLayout());

        buildUI();
    }

    // ─── Layout ───────────────────────────────────────────────────────────

    private void buildUI() {
        add(buildSidePanel(), BorderLayout.WEST);
        add(buildMapArea(), BorderLayout.CENTER);
    }

    /**
     * Side panel containing all controls — toolbar buttons stacked
     * vertically at top, palette grid below. Fixed width so the map
     * canvas in the center area knows how much horizontal space it has.
     *
     * Layout:
     * ┌─────────────┐
     * │ TOOLS │ section label
     * │ [Save] │ buttons stacked
     * │ [Load] │
     * │ [Run] │
     * │ [Random] │
     * │ [Clear] │
     * │ ─ ─ ─ │ visual separator
     * │ [Main Menu] │ destructive nav button, set apart
     * │ │
     * │ PALETTE │ section label
     * │ □ □ □ │ brush slots in a grid
     * │ □ □ □ │
     * │ ... │
     * └─────────────┘
     */
    private JPanel buildSidePanel() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(30, 30, 45));
        side.setBorder(new EmptyBorder(10, 10, 10, 10));
        side.setPreferredSize(new Dimension(GameConfig.HUD_WIDTH, GameConfig.MAP_PIXEL_HEIGHT));

        side.add(buildSectionLabel("TOOLS"));
        side.add(Box.createVerticalStrut(6));
        side.add(buildSideButton("Save", new Color(60, 130, 80), this::onSave));
        side.add(Box.createVerticalStrut(4));
        side.add(buildSideButton("Load", new Color(60, 110, 180), this::onLoad));
        side.add(Box.createVerticalStrut(4));
        side.add(buildSideButton("Run", new Color(200, 120, 50), this::onRun));
        side.add(Box.createVerticalStrut(4));
        side.add(buildSideButton("Random Fill", new Color(120, 80, 160), this::onRandomFill));
        side.add(Box.createVerticalStrut(4));
        side.add(buildSideButton("Clear", new Color(140, 50, 50), this::onClear));

        // Visual separation before the "back" action — accidental clicks
        // discarding the design are expensive.
        side.add(Box.createVerticalStrut(16));
        side.add(buildSideButton("← Main Menu", new Color(60, 60, 80), this::onBack));

        side.add(Box.createVerticalStrut(18));
        side.add(buildSectionLabel("PALETTE"));
        side.add(Box.createVerticalStrut(6));
        side.add(buildPaletteGrid());

        // Push everything to the top.
        side.add(Box.createVerticalGlue());

        return side;
    }

    private JLabel buildSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Monospaced", Font.BOLD, 12));
        label.setForeground(new Color(160, 150, 130));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton buildSideButton(String text, Color color, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    /**
     * Grid of palette slots. Replaces the old top-FlowLayout palette.
     * Uses GridLayout so all slots line up evenly regardless of count.
     */
    private JPanel buildPaletteGrid() {
        palettePanel = new JPanel(new GridLayout(0, 3, 4, 4));
        palettePanel.setOpaque(false);
        palettePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        palettePanel.setMaximumSize(new Dimension(
                GameConfig.HUD_WIDTH - 20,
                Integer.MAX_VALUE));
        rebuildPalette();
        return palettePanel;
    }

    /**
     * Map area — just the canvas now. No scroll pane: the canvas's
     * preferred size fits within the available BorderLayout.CENTER area
     * because the side panel is fixed at HUD_WIDTH.
     */
    private JPanel buildMapArea() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(15, 15, 20));
        mapCanvas = new MapCanvas();
        center.add(mapCanvas, BorderLayout.CENTER);
        return center;
    }

    private void rebuildPalette() {
        palettePanel.removeAll();
        for (String type : PALETTE_TYPES) {
            palettePanel.add(buildPaletteSlot(type));
        }
        palettePanel.revalidate();
        palettePanel.repaint();
    }

    /**
     * One clickable palette slot. Active brush gets a highlight border.
     */
    private JPanel buildPaletteSlot(String type) {
        JPanel slot = new JPanel(new BorderLayout());
        slot.setPreferredSize(new Dimension(56, 56));
        slot.setBackground(new Color(60, 50, 45));

        boolean isActive = type.equals(activeBrush);
        slot.setBorder(BorderFactory.createLineBorder(
                isActive ? new Color(255, 220, 100) : new Color(90, 75, 70),
                isActive ? 3 : 1));
        slot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Sprite preview (or color swatch fallback)
        JLabel preview = new JLabel("", JLabel.CENTER);
        BufferedImage sprite = SpriteRegistry.spriteFor(type);
        if (sprite != null) {
            preview.setIcon(new javax.swing.ImageIcon(
                    sprite.getScaledInstance(32, 32, java.awt.Image.SCALE_FAST)));
        } else {
            preview.setText(type.substring(0, 1).toUpperCase());
            preview.setForeground(Color.WHITE);
            preview.setFont(new Font("Monospaced", Font.BOLD, 18));
        }
        slot.add(preview, BorderLayout.CENTER);

        // Label below
        JLabel name = new JLabel(type, JLabel.CENTER);
        name.setFont(new Font("Monospaced", Font.PLAIN, 9));
        name.setForeground(new Color(220, 215, 200));
        slot.add(name, BorderLayout.SOUTH);

        slot.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                activeBrush = type;
                rebuildPalette();
            }
        });

        return slot;
    }

    private JButton toolbarButton(String text, Color color, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 32));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // ─── Toolbar actions ──────────────────────────────────────────────────

    private void onSave() {
        String name = JOptionPane.showInputDialog(this,
                "Save map as:", "Save Map", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.isBlank())
            return;
        try {
            editor.saveAs(name.trim());
            JOptionPane.showMessageDialog(this,
                    "Map saved as \"" + name.trim() + "\".",
                    "Save", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Save failed: " + ex.getMessage(),
                    "Save", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onLoad() {
        List<String> available = gameManager.getPlayManager()
                .getPersistenceManager().listMapDesigns();
        if (available.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No saved map designs in /maps.",
                    "Load", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String pick = (String) JOptionPane.showInputDialog(this,
                "Choose a map to load:", "Load Map",
                JOptionPane.PLAIN_MESSAGE, null,
                available.toArray(), available.get(0));
        if (pick == null)
            return;

        editor.loadMap(pick);
        mapCanvas.repaint();
    }

    private void onRun() {
        Map current = editor.getCurrentMap();
        if (current == null) {
            JOptionPane.showMessageDialog(this,
                    "No map to play.", "Run", JOptionPane.WARNING_MESSAGE);
            return;
        }
        GameScreen gameScreen = (GameScreen) screenManager
                .getScreen(ScreenManager.ScreenType.GAME);
        gameManager.setGameListener(gameScreen);
        gameManager.startGame(current);
        screenManager.showScreen(ScreenManager.ScreenType.GAME);
    }

    private void onRandomFill() {
        editor.randomlyPlaceItems(5);
        mapCanvas.repaint();
    }

    private void onClear() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Clear all objects from the map?",
                "Clear", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION)
            return;
        editor.clearMap();
        mapCanvas.repaint();
    }

    private void onBack() {
        screenManager.showScreen(ScreenManager.ScreenType.MAIN_MENU);
    }

    // ─── Screen lifecycle ─────────────────────────────────────────────────

    @Override
    public void onEnter() {
        if (editor.getCurrentMap() == null) {
            editor.startDesign();
        }
        activeBrush = null;
        rebuildPalette();
        mapCanvas.repaint();
    }

    @Override
    public void onExit() {
        // Nothing to clean up — editor state persists across exits so
        // the user can return mid-design.
    }

    // ─── Inner canvas ─────────────────────────────────────────────────────

    /**
     * Renders the editor's current Map and routes mouse clicks to
     * placement/removal. Pure UI — defers all state changes to editor.
     */
    private class MapCanvas extends JPanel {

        private static final int TS = GameConfig.TILE_SIZE;

        MapCanvas() {
            setPreferredSize(new Dimension(
                    GameConfig.MAP_PIXEL_WIDTH,
                    GameConfig.MAP_PIXEL_HEIGHT));
            setBackground(new Color(40, 30, 35));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON3) {
                        // Right click — remove
                        editor.removeObject(e.getX(), e.getY());
                    } else if (e.getButton() == MouseEvent.BUTTON1
                            && activeBrush != null) {
                        // Left click with a brush — place
                        editor.placeObject(activeBrush, e.getX(), e.getY());
                    }
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            drawGrid(g2);
            drawObjects(g2);
        }

        private void drawGrid(Graphics2D g2) {
            g2.setColor(new Color(60, 50, 50));
            for (int x = 0; x <= GameConfig.MAP_DEFAULT_WIDTH; x++) {
                g2.drawLine(x * TS, 0, x * TS, GameConfig.MAP_PIXEL_HEIGHT);
            }
            for (int y = 0; y <= GameConfig.MAP_DEFAULT_HEIGHT; y++) {
                g2.drawLine(0, y * TS, GameConfig.MAP_PIXEL_WIDTH, y * TS);
            }
        }

        private void drawObjects(Graphics2D g2) {
            Map map = editor.getCurrentMap();
            if (map == null)
                return;

            GameObject[][] grid = map.getGrid();
            for (int x = 0; x < map.getWidth(); x++) {
                for (int y = 0; y < map.getHeight(); y++) {
                    GameObject obj = grid[x][y];
                    if (obj == null)
                        continue;
                    drawObject(g2, obj, x * TS, y * TS);
                }
            }
        }

        private void drawObject(Graphics2D g2, GameObject obj, int px, int py) {
            BufferedImage sprite = SpriteRegistry.spriteFor(obj.getType());
            if (sprite != null) {
                g2.drawImage(sprite, px, py, TS, TS, null);
            } else {
                // Color-block fallback for types without sprites.
                g2.setColor(SpriteRegistry.colorFor(obj.getType()));
                g2.fillRect(px + 4, py + 4, TS - 8, TS - 8);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                g2.drawString(obj.getType().substring(0, 1).toUpperCase(),
                        px + TS / 2 - 3, py + TS / 2 + 4);
            }
        }
    }
}