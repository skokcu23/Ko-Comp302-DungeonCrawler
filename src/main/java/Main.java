import screens.*;
import controller.*;
import controller.ScreenManager.ScreenType;

import javax.swing.*;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            ScreenManager sm = ScreenManager.getInstance();
            
            GameScreen gameScreen = new GameScreen();
            GameManager.getInstance().setGameListener(gameScreen);

            sm.addScreen(ScreenManager.ScreenType.MAIN_MENU,    new MainMenuScreen());
            sm.addScreen(ScreenManager.ScreenType.GAME,         gameScreen);
            //sm.addScreen(ScreenManager.ScreenType.LOAD_GAME,    new LoadGameScreen());
            //sm.addScreen(ScreenManager.ScreenType.SETTINGS,     new SettingsScreen());
            //sm.addScreen(ScreenManager.ScreenType.ACHIEVEMENTS, new AchievementsScreen());

            sm.showScreen(ScreenType.MAIN_MENU);
            sm.launch();
        });
    }
}