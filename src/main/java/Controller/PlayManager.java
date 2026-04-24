package Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.event.KeyEvent;
import java.util.Set;
import Domain.Action;
import Domain.CharacterFactory;
import Domain.Chest;
import Domain.Enemy;
import Domain.GameObject;
import Domain.GameObjectFactory;
import Domain.Hero;
import Domain.Item;
import Domain.Knight;
import Domain.Map;
import Domain.Sorcerer;
import Domain.Stats;
import Domain.Character;
import Technical.GameConfig;
import Technical.PersistenceManager;

public class PlayManager {
    
    private Map currentMap;
    private Hero hero;
    private CharacterFactory characterFactory;
    private PersistenceManager persistenceManager;
    private GameObjectFactory gameObjectFactory;
    private MovementManager movementManager;
    
    private GameObject selectedObject;
    private List<Enemy> enemies = new ArrayList<>();

    public PlayManager() {
        this.gameObjectFactory = new GameObjectFactory();
        this.persistenceManager = new PersistenceManager(gameObjectFactory);
        this.characterFactory = new CharacterFactory();
        this.movementManager = new MovementManager();
    }

    public void requestLoad(String mapName) {
        Map loadedMap = persistenceManager.loadMap(mapName);
        this.currentMap = loadedMap;
        this.movementManager.setMap(currentMap);
    }

    public void startGame(String mapName) {
        List<Character> characters = characterFactory.initializeCharacters();
        this.currentMap = persistenceManager.loadMap(mapName);
        currentMap.placeCharacter(characters);

        for (Character character : characters) {
            if (character instanceof Hero) {
                this.hero = (Hero) character;
                break;
            }
        }

        this.movementManager.setMap(currentMap);

        // DEBUG
        /*System.out.println("Map loaded. Grid contents:");
        for (int x = 0; x < currentMap.getWidth(); x++) {
            for (int y = 0; y < currentMap.getHeight(); y++) {
                GameObject obj = currentMap.getObject(x, y);
                if (obj != null) {
                    System.out.println("  " + obj.getType() + " at (" + x + "," + y + ")");
                }
            }
        }*/
    }

    private static final double ENERGY_DRAIN_PER_SECOND = 2.0;
    private double energyAccumulator = 0.0;

    public void moveHero(double deltaTime) {
        if (hero == null || currentMap == null)
            return;
        movementManager.moveChar(hero, deltaTime);

        boolean moving = hero.getVx() != 0 || hero.getVy() != 0;
        if (moving) {
            energyAccumulator += ENERGY_DRAIN_PER_SECOND * deltaTime;
            int drain = (int) energyAccumulator;
            if (drain >= 1) {
                energyAccumulator -= drain;
                int current = hero.getStats().getEnergy();
                hero.getStats().setEnergy(Math.max(0, current - drain));
            }
        }
    }

    public void updateEnemies(double deltaTime) {
        for (Enemy enemy : enemies) {
            enemy.updateAI(hero);
            movementManager.moveChar(enemy, deltaTime);
        }
    }
    


    public void handleInput(Set<Integer> pressedKeys) {
        if (hero == null)
            return;

        double vx = 0, vy = 0;

        if (pressedKeys.contains(KeyEvent.VK_W) || pressedKeys.contains(KeyEvent.VK_UP))
            vy = -hero.getSpeed();
        if (pressedKeys.contains(KeyEvent.VK_S) || pressedKeys.contains(KeyEvent.VK_DOWN))
            vy = hero.getSpeed();
        if (pressedKeys.contains(KeyEvent.VK_A) || pressedKeys.contains(KeyEvent.VK_LEFT))
            vx = -hero.getSpeed();
        if (pressedKeys.contains(KeyEvent.VK_D) || pressedKeys.contains(KeyEvent.VK_RIGHT))
            vx = hero.getSpeed();

        if (vx != 0 && vy != 0) {
            vx *= GameConfig.DIAGONAL_FACTOR;
            vy *= GameConfig.DIAGONAL_FACTOR;
        }

        hero.setVx(vx);
        hero.setVy(vy);
    }

    public List<Action> clickObject(int mouseX, int mouseY) {
        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        String objectType = currentMap.getType(tileX, tileY);

        if (objectType == null) {
            this.selectedObject = null;
            return null;
        }

        // NEW: check if hero is close enough to interact
        if (hero != null) {
            int dist = Math.max(
                    Math.abs(hero.getTileX() - tileX),
                    Math.abs(hero.getTileY() - tileY));
            if (dist > GameConfig.INTERACTION_TILE_RANGE) {
                this.selectedObject = null;
                return null;
            }
        }

        GameObject object = currentMap.getObject(tileX, tileY);
        this.selectedObject = object;

        List<Action> actionList = object.getInteractions();
        List<Action> enhancedActions = new ArrayList<>();

        for (Action action : actionList) {
            String actionName = action.getActionName();

            if (actionName.equals("take")) {
                int finalTileX = tileX;
                int finalTileY = tileY;
                enhancedActions.add(new Action("take", () -> takeItem(finalTileX * GameConfig.TILE_SIZE, finalTileY * GameConfig.TILE_SIZE)));
            } else {
                enhancedActions.add(action);
            }
        }

        return enhancedActions;
    }

    public void takeItem(int mouseX, int mouseY) {
        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        GameObject object = currentMap.getObject(tileX, tileY);

        if (object == null || !(object instanceof Item)) {
            return;
        }

        Item item = (Item) object;
        boolean success = hero.placeInventory(item);

        if (success) {
            currentMap.removeObject(tileX, tileY);
        }
    }

    public List<Action> clickInventoryItem(int index) {
        if (hero == null || hero.getInventory() == null) {
            return null;
        }
        Item item = hero.getInventory().getItem(index);
        if (item == null) {
            this.selectedObject = null;
            return null;
        }
        this.selectedObject = item;

        return item.getInteractions();
    }



    public List<Item> clickOpen() {
        if (selectedObject == null || !(selectedObject instanceof Chest)) {
            return null;
        }

        Chest chest = (Chest) selectedObject;
        List<Item> itemList = chest.getItems();
        return itemList;
    }

    public void clickEat() {
        if (selectedObject == null || !(selectedObject instanceof Item)) {
            return;
        }

        Item item = (Item) selectedObject;
        Stats stats = item.getStats();

        boolean success = hero.updateStats(stats);

        if (success) {
            // Remove consumed item from inventory
            hero.getInventory().removeItem(item);
            this.selectedObject = null;
        }
    }
    public void spawnEnemy() {
        if (currentMap == null || hero == null) return;
        if (enemies.size() >= GameConfig.MAX_ENEMIES_ON_FLOOR) return;

        Random rand = new Random();
        double roll = rand.nextDouble();

        Enemy enemy;
        if (roll < GameConfig.KNIGHT_SPAWN_CHANCE) {
            enemy = new Knight();
            enemy.setType("Knight");
        } else if (roll < GameConfig.KNIGHT_SPAWN_CHANCE + GameConfig.SORCERER_SPAWN_CHANCE) {
            enemy = new Sorcerer();
            enemy.setType("Sorcerer");
        } else {
            return;
        }

        List<int[]> emptyTiles = currentMap.getEmptyTiles();
        if (emptyTiles.isEmpty()) return;

        int[] tile = emptyTiles.get(rand.nextInt(emptyTiles.size()));
        enemy.placeAtTile(tile[0], tile[1]);
        enemies.add(enemy);
        System.out.println("Spawned " + enemy.getType() + " at tile (" + tile[0] + "," + tile[1] + ")");
    }   

    // ========================
    // Getters
    // ========================

    public Map getCurrentMap() {
        return currentMap;
    }

    public Hero getHero() {
        return hero;
    }

    public GameObject getSelectedObject() {
        return selectedObject;
    }
    public List<Enemy> getEnemies() {
    return enemies;
}
}
