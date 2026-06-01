import UI.Screens.*;
import UI.managers.ScreenManager;
import UI.managers.ScreenManager.ScreenType;
import controller.*;
import domain.gameobjects.ChestEventBus;
import domain.gameobjects.SearchableEventBus;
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
        PlayManager playManager = new PlayManager(characterFactory, persistenceManager, movementManager,
                gameObjectFactory);
        StatusTickSystem statusTickSystem = new StatusTickSystem();
        LevelEditor levelEditor = new LevelEditor(gameObjectFactory, persistenceManager); // NEW
        GameManager gameManager = new GameManager(playManager, statusTickSystem, screenManager, levelEditor);
        SwingUtilities.invokeLater(() -> {
            GameScreen gameScreen = new GameScreen(screenManager, gameManager);
            ChestEventBus.subscribe(chest -> {
                JFrame parent = screenManager.getFrame();
                gameManager.pauseGame();
                new ChestDialog(parent, chest, gameManager).setVisible(true);
                gameManager.resumeGame();
            });
            SearchableEventBus.subscribe(location -> {
                JFrame parent = screenManager.getFrame();
                gameManager.pauseGame();
                new SearchableDialog(parent, location, gameManager).setVisible(true);
                gameManager.resumeGame();
            });
            MainMenuScreen mainMenuScreen = new MainMenuScreen(screenManager, gameManager);
            LoadGameScreen loadGameScreen = new LoadGameScreen(screenManager, gameManager);
            LoadMapScreen loadMapScreen = new LoadMapScreen(screenManager, gameManager);
            DesignScreen designScreen = new DesignScreen(screenManager, gameManager);

            gameManager.setGameListener(gameScreen);

            GameOverScreen gameOverScreen = new GameOverScreen(screenManager);

            screenManager.addScreen(ScreenManager.ScreenType.MAIN_MENU, mainMenuScreen);
            screenManager.addScreen(ScreenManager.ScreenType.GAME, gameScreen);
            screenManager.addScreen(ScreenManager.ScreenType.LOAD_GAME, loadGameScreen);
            screenManager.addScreen(ScreenManager.ScreenType.LOAD_MAP, loadMapScreen);
            screenManager.addScreen(ScreenManager.ScreenType.GAME_OVER, gameOverScreen);
            screenManager.addScreen(ScreenManager.ScreenType.DESIGN, designScreen);

            GameWonScreen gameWonScreen = new GameWonScreen(screenManager);

            screenManager.addScreen(ScreenManager.ScreenType.GAME_WON, gameWonScreen);

            screenManager.showScreen(ScreenType.MAIN_MENU);
            screenManager.launch();
        });

    }
}