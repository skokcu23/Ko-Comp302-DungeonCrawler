package UI.Screens;

import config.GameConfig;
import controller.GameManager;
import UI.interfaces.Screen;
import UI.managers.ScreenManager;
import UI.managers.ScreenManager.ScreenType;

import java.awt.*;
import javax.swing.*;

public class MainMenuScreen extends JPanel implements Screen {

    private static final int WIDTH = GameConfig.MAP_PIXEL_WIDTH + GameConfig.HUD_WIDTH;
    private static final int HEIGHT = GameConfig.MAP_PIXEL_HEIGHT;

    ScreenManager screenManager;
    GameManager gameManager;

    public MainMenuScreen(ScreenManager screenManager, GameManager gameManager) {
        this.screenManager = screenManager;
        this.gameManager = gameManager;
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(20, 20, 30));
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel title = new JLabel("KURAWLER", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 56));
        title.setForeground(new Color(220, 215, 200));
        title.setBorder(BorderFactory.createEmptyBorder(HEIGHT / 6, 0, 0, 0));
        add(title, BorderLayout.NORTH);

        // Button panel
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        buttons.add(menuButton("New Game", () -> startNewGame()));
        buttons.add(Box.createVerticalStrut(15));

        buttons.add(menuButton("Play Map",
                () -> screenManager.showScreen(ScreenManager.ScreenType.LOAD_MAP)));
        buttons.add(Box.createVerticalStrut(15));

        buttons.add(menuButton("Design",
                () -> screenManager.showScreen(ScreenManager.ScreenType.DESIGN)));
        buttons.add(Box.createVerticalStrut(15));

        buttons.add(menuButton("Load Game",
                () -> screenManager.showScreen(ScreenManager.ScreenType.LOAD_GAME)));
        buttons.add(Box.createVerticalStrut(15));

        // buttons.add(menuButton("Achievements", () ->
        // ScreenManager.getInstance().showScreen(ScreenManager.ACHIEVEMENTS)));
        // buttons.add(Box.createVerticalStrut(15));

        // buttons.add(menuButton("Settings", () ->
        // ScreenManager.getInstance().showScreen(ScreenManager.SETTINGS)));
        // buttons.add(Box.createVerticalStrut(15));

        buttons.add(menuButton("Quit", () -> System.exit(0)));

        JPanel center = new JPanel(new GridBagLayout()); // centers the button column
        center.setOpaque(false);
        center.add(buttons);
        add(center, BorderLayout.CENTER);
    }

    private JButton menuButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 22));
        btn.setPreferredSize(new Dimension(220, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void startNewGame() {
        gameManager.startGame();
        screenManager.showScreen(ScreenType.GAME);
    }

    @Override
    public void onEnter() {
        /* play menu music */
        gameManager.resetSession();
    }

    @Override
    public void onExit() {
        /* stop music */ }
}