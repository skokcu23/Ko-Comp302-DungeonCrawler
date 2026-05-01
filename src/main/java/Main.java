import javax.swing.SwingUtilities;

import Controller.GameManager;
import Controller.ScreenManager;
import Controller.ScreenManager.ScreenType;
import Screens.GameScreen;
import Screens.LoadGameScreen;
import Screens.MainMenuScreen;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            ScreenManager sm = ScreenManager.getInstance();

            GameScreen gameScreen = new GameScreen();
            GameManager.getInstance().setGameListener(gameScreen);

            sm.addScreen(ScreenManager.ScreenType.MAIN_MENU, new MainMenuScreen());
            sm.addScreen(ScreenManager.ScreenType.GAME, gameScreen);
            sm.addScreen(ScreenManager.ScreenType.LOAD_GAME, new LoadGameScreen());
            // sm.addScreen(ScreenManager.ScreenType.SETTINGS, new SettingsScreen());
            // sm.addScreen(ScreenManager.ScreenType.ACHIEVEMENTS, new
            // AchievementsScreen());

            sm.showScreen(ScreenType.MAIN_MENU);
            sm.launch();
        });
    }
}