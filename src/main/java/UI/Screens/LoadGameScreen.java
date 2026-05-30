package UI.Screens;

import controller.*;
import config.GameConfig;
import persistance.PersistenceManager;
import UI.interfaces.Screen;
import UI.managers.ScreenManager;

import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoadGameScreen extends JPanel implements Screen {

    private static final int WIDTH = GameConfig.MAP_PIXEL_WIDTH + GameConfig.HUD_WIDTH;
    private static final int HEIGHT = GameConfig.MAP_PIXEL_HEIGHT;

    private JPanel saveListPanel;
    private JLabel statusLabel;

    ScreenManager screenManager;
    GameManager gameManager;

    public LoadGameScreen(ScreenManager screenManager, GameManager gameManager) {
        this.gameManager = gameManager;
        this.screenManager = screenManager;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(20, 20, 30));
        setLayout(new BorderLayout());
        buildUI();

    }

    private void buildUI() {
        // ── Top bar ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(30, 40, 10, 40));

        JLabel title = new JLabel("LOAD GAME");
        title.setFont(new Font("Monospaced", Font.BOLD, 32));
        title.setForeground(new Color(220, 215, 200));
        topBar.add(title, BorderLayout.WEST);

        JButton backBtn = navButton("← Back",
                () -> screenManager.showScreen(ScreenManager.ScreenType.MAIN_MENU));
        topBar.add(backBtn, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // ── Save list (scrollable) ────────────────────────────────────────────
        saveListPanel = new JPanel();
        saveListPanel.setLayout(new BoxLayout(saveListPanel, BoxLayout.Y_AXIS));
        saveListPanel.setBackground(new Color(20, 20, 30));
        saveListPanel.setBorder(new EmptyBorder(10, 40, 10, 40));

        JScrollPane scroll = new JScrollPane(saveListPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // ── Bottom status bar ─────────────────────────────────────────────────
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(120, 120, 140));
        statusLabel.setBorder(new EmptyBorder(8, 40, 12, 40));
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void refreshSaveList() {
        saveListPanel.removeAll();

        PersistenceManager pm = gameManager
                .getPlayManager().getPersistenceManager();
        List<String> saveNames = pm.listGameSaves();

        if (saveNames.isEmpty()) {
            JLabel empty = new JLabel("No save files found in /saves");
            empty.setFont(new Font("Monospaced", Font.ITALIC, 16));
            empty.setForeground(new Color(100, 100, 120));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            saveListPanel.add(Box.createVerticalStrut(40));
            saveListPanel.add(empty);
        }

        for (String name : saveNames) {
            saveListPanel.add(saveSlotCard(name));
            saveListPanel.add(Box.createVerticalStrut(12));
        }

        saveListPanel.revalidate();
        saveListPanel.repaint();
        statusLabel.setText("Found " + saveNames.size() + " save file(s)");
    }

    private JPanel saveSlotCard(String saveName) {
        JPanel card = new JPanel(new BorderLayout());
        card.setMaximumSize(new Dimension(WIDTH - 80, 80));
        card.setPreferredSize(new Dimension(WIDTH - 80, 80));
        card.setBackground(new Color(40, 40, 55));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
                new EmptyBorder(12, 16, 12, 16)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Left — save name + last-modified time read from the file system.
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(saveName);
        nameLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        nameLabel.setForeground(new Color(220, 215, 200));

        JLabel timeLabel = new JLabel(lastModifiedString(saveName));
        timeLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        timeLabel.setForeground(new Color(140, 140, 160));

        info.add(nameLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(timeLabel);
        card.add(info, BorderLayout.WEST);

        // Right — Load button: resumes the saved play session.
        JButton loadBtn = actionButton("LOAD", new Color(50, 120, 220), () -> {
            statusLabel.setText("Loading " + saveName + "...");
            GameScreen gameScreen = (GameScreen) screenManager
                    .getScreen(ScreenManager.ScreenType.GAME);
            gameManager.setGameListener(gameScreen);
            gameManager.loadGame(saveName);
            screenManager.showScreen(ScreenManager.ScreenType.GAME);
        });
        card.add(loadBtn, BorderLayout.EAST);

        // Hover highlight — preserved from the previous version.
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(50, 50, 70));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setBackground(new Color(40, 40, 55));
            }
        });

        return card;
    }

    /**
     * Reads the save file's last-modified timestamp and formats it as
     * "yyyy-MM-dd HH:mm". Falls back to a placeholder if reading fails.
     */
    private String lastModifiedString(String saveName) {
        java.io.File file = new java.io.File(
                PersistenceManager.SAVES_DIR,
                saveName + PersistenceManager.SAVE_EXTENSION);
        try {
            java.nio.file.attribute.BasicFileAttributes attrs = java.nio.file.Files.readAttributes(
                    file.toPath(),
                    java.nio.file.attribute.BasicFileAttributes.class);
            java.time.LocalDateTime modified = java.time.LocalDateTime.ofInstant(
                    attrs.lastModifiedTime().toInstant(),
                    java.time.ZoneId.systemDefault());
            return modified.format(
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

    @Override
    public void onEnter() {
        refreshSaveList(); // always refresh file list when screen opens
    }

    @Override
    public void onExit() {
    }
}