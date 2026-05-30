import UI.Screens.*;
import UI.ScreenManager;
import UI.ScreenManager.ScreenType;
import controller.*;
import factory.CharacterFactory;
import factory.GameObjectFactory;
import persistance.PersistenceManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        ScreenManager screenManager = new ScreenManager();
        GameObjectFactory gameObjectFactory = new GameObjectFactory();
        CharacterFactory characterFactory = new CharacterFactory();
        MovementManager movementManager = new MovementManager();
        PersistenceManager persistenceManager = new PersistenceManager(gameObjectFactory);
        PlayManager playManager = new PlayManager(characterFactory, persistenceManager, movementManager);
        StatusTickSystem statusTickSystem = new StatusTickSystem();
        LevelEditor levelEditor = new LevelEditor(gameObjectFactory, persistenceManager); // NEW
        GameManager gameManager = new GameManager(playManager, statusTickSystem, screenManager, levelEditor);

        SwingUtilities.invokeLater(() -> {
            GameScreen gameScreen = new GameScreen(screenManager, gameManager);
            MainMenuScreen mainMenuScreen = new MainMenuScreen(screenManager, gameManager);
            LoadGameScreen loadGameScreen = new LoadGameScreen(screenManager, gameManager);

            gameManager.setGameListener(gameScreen);

            GameOverScreen gameOverScreen = new GameOverScreen(screenManager);

            screenManager.addScreen(ScreenManager.ScreenType.MAIN_MENU, mainMenuScreen);
            screenManager.addScreen(ScreenManager.ScreenType.GAME, gameScreen);
            screenManager.addScreen(ScreenManager.ScreenType.LOAD_GAME, loadGameScreen);
            screenManager.addScreen(ScreenManager.ScreenType.GAME_OVER, gameOverScreen);
            // sm.addScreen(ScreenManager.ScreenType.SETTINGS, new SettingsScreen());
            // sm.addScreen(ScreenManager.ScreenType.ACHIEVEMENTS, new
            // AchievementsScreen());

            screenManager.showScreen(ScreenType.MAIN_MENU);
            screenManager.launch();
        });

    }
}
