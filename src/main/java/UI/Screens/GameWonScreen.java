package UI.Screens;

import UI.interfaces.Screen;
import UI.managers.ScreenManager;
import config.GameConfig;

import javax.swing.*;
import java.awt.*;

public class GameWonScreen extends JPanel implements Screen {

    private ScreenManager screenManager;

    public GameWonScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        setPreferredSize(new Dimension(GameConfig.MAP_PIXEL_WIDTH + 200, GameConfig.MAP_PIXEL_HEIGHT));
        setBackground(Color.BLACK);
        setLayout(new GridBagLayout());

        JLabel title = new JLabel("YOU WON!");
        title.setFont(new Font("Monospaced", Font.BOLD, 48));
        title.setForeground(new Color(50, 200, 50));

        JButton menuBtn = new JButton("MAIN MENU");
        menuBtn.setFont(new Font("Monospaced", Font.BOLD, 16));
        menuBtn.setBackground(new Color(60, 60, 75));
        menuBtn.setForeground(new Color(220, 215, 200));
        menuBtn.setFocusPainted(false);
        menuBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menuBtn.addActionListener(e -> {
            screenManager.showScreen(ScreenManager.ScreenType.MAIN_MENU);
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 0, 40, 0);
        add(title, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(menuBtn, gbc);
    }

    @Override
    public void onEnter() {
    }

    @Override
    public void onExit() {
    }
}
