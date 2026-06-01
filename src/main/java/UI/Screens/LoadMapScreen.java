package UI.Screens;

import controller.*;
import config.GameConfig;
import domain.world.Map;
import persistance.PersistenceManager;
import UI.interfaces.Screen;
import UI.managers.ScreenManager;

import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Screen that lists saved map designs (maps/*.map.json) and lets the player
 * start a fresh game session on any of them.
 */
public class LoadMapScreen extends JPanel implements Screen {

    private static final int WIDTH  = GameConfig.MAP_PIXEL_WIDTH + GameConfig.HUD_WIDTH;
    private static final int HEIGHT = GameConfig.MAP_PIXEL_HEIGHT;

    private JPanel   mapListPanel;
    private JLabel   statusLabel;

    private final ScreenManager screenManager;
    private final GameManager   gameManager;

    public LoadMapScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager   = gameManager;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(20, 20, 30));
        setLayout(new BorderLayout());
        buildUI();
    }

    // ─── Build static UI skeleton ─────────────────────────────────────────────

    private void buildUI() {
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(30, 40, 10, 40));

        JLabel title = new JLabel("SELECT MAP");
        title.setFont(new Font("Monospaced", Font.BOLD, 32));
        title.setForeground(new Color(220, 215, 200));
        topBar.add(title, BorderLayout.WEST);

        JButton backBtn = navButton("← Back",
                () -> screenManager.showScreen(ScreenManager.ScreenType.MAIN_MENU));
        topBar.add(backBtn, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Scrollable map list
        mapListPanel = new JPanel();
        mapListPanel.setLayout(new BoxLayout(mapListPanel, BoxLayout.Y_AXIS));
        mapListPanel.setBackground(new Color(20, 20, 30));
        mapListPanel.setBorder(new EmptyBorder(10, 40, 10, 40));

        JScrollPane scroll = new JScrollPane(mapListPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // Bottom status bar
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(120, 120, 140));
        statusLabel.setBorder(new EmptyBorder(8, 40, 12, 40));
        add(statusLabel, BorderLayout.SOUTH);
    }

    // ─── Dynamic list refresh (called on every onEnter) ───────────────────────

    private void refreshMapList() {
        mapListPanel.removeAll();

        PersistenceManager pm = gameManager.getPlayManager().getPersistenceManager();
        List<String> mapNames = pm.listMapDesigns();

        if (mapNames.isEmpty()) {
            JLabel empty = new JLabel("No map files found in /maps  —  design one first!");
            empty.setFont(new Font("Monospaced", Font.ITALIC, 15));
            empty.setForeground(new Color(100, 100, 120));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            mapListPanel.add(Box.createVerticalStrut(40));
            mapListPanel.add(empty);
        }

        for (String name : mapNames) {
            mapListPanel.add(mapCard(name, pm));
            mapListPanel.add(Box.createVerticalStrut(12));
        }

        mapListPanel.revalidate();
        mapListPanel.repaint();
        statusLabel.setText("Found " + mapNames.size() + " map file(s) — click PLAY to start");
    }

    // ─── Single map card ──────────────────────────────────────────────────────

    private JPanel mapCard(String mapName, PersistenceManager pm) {
        JPanel card = new JPanel(new BorderLayout());
        card.setMaximumSize(new Dimension(WIDTH - 80, 80));
        card.setPreferredSize(new Dimension(WIDTH - 80, 80));
        card.setBackground(new Color(40, 40, 55));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
                new EmptyBorder(12, 16, 12, 16)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Left — map name + last-modified timestamp
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(mapName);
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        nameLabel.setForeground(new Color(220, 215, 200));

        JLabel timeLabel = new JLabel(lastModifiedString(mapName));
        timeLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        timeLabel.setForeground(new Color(140, 140, 160));

        info.add(nameLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(timeLabel);
        card.add(info, BorderLayout.WEST);

        // Right — PLAY button
        JButton playBtn = actionButton("PLAY", new Color(60, 160, 80), () -> {
            statusLabel.setText("Loading map \"" + mapName + "\" ...");
            SwingUtilities.invokeLater(() -> startGameFromMap(mapName, pm));
        });
        card.add(playBtn, BorderLayout.EAST);

        // Hover highlight
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(50, 50, 70));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(40, 40, 55));
            }
        });

        return card;
    }

    // ─── Launch a new game session on the chosen map ──────────────────────────

    private void startGameFromMap(String mapName, PersistenceManager pm) {
        Map map = pm.loadMap(mapName);

        // Wire the GameScreen as the render listener before handing off
        GameScreen gameScreen = (GameScreen) screenManager.getScreen(ScreenManager.ScreenType.GAME);
        gameManager.setGameListener(gameScreen);

        gameManager.startGame(map);
        screenManager.showScreen(ScreenManager.ScreenType.GAME);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private String lastModifiedString(String mapName) {
        java.io.File file = new java.io.File(
                PersistenceManager.MAPS_DIR,
                mapName + PersistenceManager.MAP_EXTENSION);
        try {
            java.nio.file.attribute.BasicFileAttributes attrs =
                    java.nio.file.Files.readAttributes(
                            file.toPath(),
                            java.nio.file.attribute.BasicFileAttributes.class);
            java.time.LocalDateTime modified = java.time.LocalDateTime.ofInstant(
                    attrs.lastModifiedTime().toInstant(),
                    java.time.ZoneId.systemDefault());
            return "Last edited: " + modified.format(
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception e) {
            return "—";
        }
    }

    private JButton actionButton(String text, Color color, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(100, 44));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(color.darker(), 1));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton navButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Monospaced", Font.PLAIN, 14));
        btn.setBackground(new Color(40, 40, 55));
        btn.setForeground(new Color(180, 180, 200));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 100), 1));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // ─── Screen lifecycle ─────────────────────────────────────────────────────

    @Override
    public void onEnter() {
        refreshMapList(); // always re-scan /maps on entry
    }

    @Override
    public void onExit() { }
}