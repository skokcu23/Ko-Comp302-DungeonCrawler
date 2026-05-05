package Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import Domain.Action;
import Domain.Character;
import Domain.CharacterFactory;
import Domain.Chest;
import Domain.Enemy;
import Domain.GameObject;
import Domain.Hero;
import Domain.Item;
import Domain.LifetimeStatus;
import Domain.Map;
import Domain.Stats;
import Interfaces.World;
import Technical.GameConfig;
import Technical.PersistenceManager;

public class PlayManager implements World {

    private Map currentMap;
    private Hero hero;
    private CharacterFactory characterFactory;
    private PersistenceManager persistenceManager;
    private MovementManager movementManager;
    private EnemySpawner enemySpawner;
    private EnemyUpdateManager updateManager;
    private GameObject selectedObject;
    private List<Enemy> enemies = new ArrayList<>();
    private InputHandler inputHandler;
    private static final double ENERGY_DRAIN_PER_SECOND = 2.0;
    private double energyAccumulator = 0.0;

    // ========================
    // CONSTRUCTOR
    // ========================
    public PlayManager(CharacterFactory characterFactory, PersistenceManager persistenceManager,
            MovementManager movementManager) {

        this.persistenceManager = persistenceManager;
        this.characterFactory = characterFactory;
        this.movementManager = movementManager;
    }

    public void requestLoad(String mapName) {
        Map loadedMap = persistenceManager.loadMap(mapName);
        this.currentMap = loadedMap;
        this.movementManager.setMap(currentMap);
    }

    private void initializeSubsystems() {
        this.movementManager.setMap(currentMap);
        this.inputHandler = new InputHandler(hero);
        this.enemySpawner = new EnemySpawner(currentMap, hero, enemies, characterFactory);
        this.updateManager = new EnemyUpdateManager(enemies, movementManager, hero);
    }

    public void loadGame(Map map, Hero hero) {
        this.currentMap = map;
        this.hero = hero;
        this.enemies = new ArrayList<>();

        initializeSubsystems();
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

        enemies.clear();

        initializeSubsystems();

    }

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

    // ========================
    // ENEMY UPDATE
    // ========================
    public void updateEnemies(double deltaTime) {
        updateManager.update(deltaTime);
    }

    // ========================
    // INPUT HANDLE
    // ========================
    public void handleInput(Set<Integer> pressedKeys) {
        inputHandler.handle(pressedKeys);
    }

    // ========================
    // ITEM INTERACTIONS
    // ========================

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

        List<Action> actionList = selectedObject.getInteractions();
        return actionList;
    }

    public GameObject takeItem(int x, int y) {

        int tileX = x;
        int tileY = y;

        GameObject object = currentMap.getObject(tileX, tileY);

        if (object == null || !(object instanceof Item)) {
            return null;
        }

        Item item = (Item) object;
        boolean success = hero.placeInventory(item);

        if (success) {

            currentMap.removeObject(tileX, tileY);
            return object;
        }
        return null;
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

    // ========================
    // ENEMY SPAWN
    // ========================
    public void spawnEnemy() {
        enemySpawner.update();
    }

    // ========================
    // Getters
    // ========================

    public Map getCurrentMap() {
        return currentMap;
    }

    @Override
    public Hero getHero() {
        return hero;
    }

    public GameObject getSelectedObject() {
        return selectedObject;
    }

    @Override
    public List<Enemy> getEnemies() {
        return enemies;
    }

    public PersistenceManager getPersistenceManager() {
        return this.persistenceManager;
    }

    @Override
    public Map getMap() {
        return currentMap;
    }

    @Override
    public void removeEntity(Character entity) {
        if (entity instanceof Enemy enemy) {
            enemies.remove(enemy);
        }
        // Note: we deliberately do not remove the Hero here.
        // Hero death is a game-over condition handled elsewhere; statuses
        // shouldn't be able to silently delete the player.
    }

    @Override
    public void spawnEntity(Character entity) {
        if (entity instanceof Enemy enemy) {
            enemies.add(enemy);
        }
        // Hero spawning is handled by startGame/loadGame, not by this method.
    }
}
