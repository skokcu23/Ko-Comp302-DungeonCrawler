package UI.managers;

import javax.swing.*;

import UI.interfaces.Screen;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ScreenManager {
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel container;
    private Map<ScreenType, JPanel> screens = new HashMap<>();

    public enum ScreenType {
        MAIN_MENU,
        GAME,
        LOAD_GAME,
        LOAD_MAP,
        DESIGN,
        GAME_OVER,
        GAME_WON
    }

    public ScreenManager() {
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        frame = new JFrame("My Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setResizable(false);
        frame.add(container);
    }

    public void addScreen(ScreenType type, JPanel screen) {
        screens.put(type, screen);
        container.add(screen, type.name());
    }

    public void showScreen(ScreenType type) {
        cardLayout.show(container, type.name());

        JPanel next = screens.get(type);
        if (next instanceof Screen s) {
            s.onEnter();
        }

        frame.revalidate();
        frame.repaint();
    }

    public JPanel getScreen(ScreenType type) {
        return screens.get(type);
    }

    public JFrame getFrame() {
        return frame;
    }

    public void launch() {
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}