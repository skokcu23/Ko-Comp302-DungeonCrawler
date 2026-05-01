package Controller;

import javax.swing.*;

import Interfaces.Screen;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class ScreenManager {
    private static ScreenManager instance;
    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel container;
    private Map<ScreenType, JPanel> screens = new HashMap<>();

    public enum ScreenType {
        MAIN_MENU,
        GAME,
        LOAD_GAME,
        SETTINGS,
        ACHIEVEMENTS
    }

    private ScreenManager() {
        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);

        frame = new JFrame("My Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setResizable(false);
        frame.add(container);
    }

    public static ScreenManager getInstance() {
        if (instance == null)
            instance = new ScreenManager();
        return instance;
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
