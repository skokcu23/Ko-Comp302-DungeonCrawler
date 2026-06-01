package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import config.GameConfig;
import domain.action.ActionContext;
import domain.action.Actions;
import domain.action.ClickResult;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Item;
import domain.gameobjects.Scroll;
import domain.gameobjects.SearchableLocation;
import domain.world.Map;
import domain.world.World;
import domain.character.Character;
import factory.CharacterFactory;
import factory.GameObjectFactory;
import persistance.PersistenceManager;

public class PlayManager implements World {

    private Map currentMap;
    private Hero hero;
    private CharacterFactory characterFactory;
    private PersistenceManager persistenceManager;
    private MovementManager movementManager;
    private GameObjectFactory gameObjectFactory;
    private EnemySpawner enemySpawner;
    private EnemyUpdateManager updateManager;
    private List<Enemy> enemies = new ArrayList<>();
    private InputHandler inputHandler;
    private List<ShadowClone> clones = new ArrayList<>(); // NEW
    private final List<Hitbox> hitboxes = new ArrayList<>();

    // ========================
    // CONSTRUCTOR
    // ========================
    public PlayManager(CharacterFactory characterFactory, PersistenceManager persistenceManager,
            MovementManager movementManager, GameObjectFactory gameObjectFactory) {

        this.persistenceManager = persistenceManager;
        this.characterFactory = characterFactory;
        this.movementManager = movementManager;
        this.gameObjectFactory = gameObjectFactory;
    }

    private void initializeSubsystems() {
        this.movementManager.setMap(currentMap);
        this.inputHandler = new InputHandler(hero);
        this.enemySpawner = new EnemySpawner(currentMap, hero, enemies, characterFactory);
        this.updateManager = new EnemyUpdateManager(enemies, movementManager, this);
    }

    public void loadGame(Map map, Hero hero) {
        gameWon = false;
        this.currentMap = map;
        this.hero = hero;
        this.enemies = new ArrayList<>();

        initializeSubsystems();
    }

    public void startGame(String mapName) {
        gameWon = false;
        Map loaded = persistenceManager.loadMap(mapName);
        startGameWithMap(loaded);
    }

    public void startGame(Map map) {
        startGameWithMap(map);
    }

    /**
     * Start a play session using a Map that's already in memory.
     * Used by DesignScreen's "Run in play mode" — no disk roundtrip.
     */
    public void startGameWithMap(Map map) {
        reset();
        fillEmptyContainers(map); // ensure no chest is a dud
        ensureFinishScrollExists(map);
        List<Character> characters = characterFactory.initializeCharacters();
        this.currentMap = map;
        currentMap.placeCharacter(characters);

        for (Character character : characters) {
            if (character instanceof Hero) {
                this.hero = (Hero) character;
                break;
            }
        }

        initializeSubsystems();
    }

    private void fillEmptyContainers(Map map) {
        GameObject[][] grid = map.getGrid();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (grid[x][y] instanceof Chest chest && chest.getItems().isEmpty()) {
                    gameObjectFactory.fillChestRandomly(chest);
                } else if (grid[x][y] instanceof SearchableLocation loc && loc.getItems().isEmpty()) {
                    gameObjectFactory.fillSearchableRandomly(loc);
                }
            }
        }
    }

    /**
     * Clears all runtime state so a fresh game can begin.
     * Called by startGame() and should also be called by GameManager
     * before launching a new session.
     */
    public void reset() {
        enemies.clear();
        clones.clear();
        hitboxes.clear();
        hero = null;
        currentMap = null;
    }

    // ========================
    // HERO MOVE
    // ========================
    public void moveHero(double deltaTime) {
        if (hero == null || currentMap == null)
            return;
        hero.notifyMotion(hero.getVx(), hero.getVy(), deltaTime);
        movementManager.moveChar(hero, deltaTime);
        hero.onTick(deltaTime);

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

    public ClickResult clickObject(int mouseX, int mouseY) {
        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        GameObject object = currentMap.getObject(tileX, tileY);
        if (object == null) {
            return new ClickResult(null, null);
        }
        if (!isWithinInteractionRange(tileX, tileY)) {
            return new ClickResult(null, null);
        }
        return new ClickResult(object, object.getInteractions());
    }

    public void heroAttackToward(int mouseX, int mouseY) {

        if (hero == null)
            return;
        ActionContext ctx = new ActionContext(null, hero, this, mouseX, mouseY);
        if (Actions.HERO_ATTACK.canExecute(ctx)) {
            Actions.HERO_ATTACK.execute(ctx);
        }
        // If can't execute (cooldown/energy), silently ignore.
    }

    private boolean isWithinInteractionRange(int tileX, int tileY) {
        if (hero == null)
            return true; // no hero → no constraint (edge case)
        int dist = Math.max(
                Math.abs(hero.getTileX() - tileX),
                Math.abs(hero.getTileY() - tileY));
        return dist <= GameConfig.INTERACTION_TILE_RANGE;
    }

    public ClickResult clickInventoryItem(int index) {
        if (hero == null || hero.getInventory() == null) {
            return new ClickResult(null, null);
        }
        Item item = hero.getInventory().getItem(index);
        if (item == null) {
            return new ClickResult(null, null);
        }
        return new ClickResult(item, item.getInteractions());
    }

    // ========================
    // ENEMY SPAWN
    // ========================
    public void spawnEnemy() {
        enemySpawner.spawnEnemy();
        ;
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

    // ========================
    // WORLD METHODS
    // ========================
    @Override
    public void removeEntity(Character entity) {
        if (entity instanceof Enemy enemy) {
            enemies.remove(enemy);
        } else if (entity instanceof ShadowClone clone) {
            // Symmetric to spawnEntity: detach happens here so the
            // clone always unsubscribes when it leaves the world,
            // regardless of who initiated the removal.
            clone.detach();
            clones.remove(clone);
        }
        // Hero is deliberately not handled — see existing comment.
    }

    @Override
    public void spawnEntity(Character entity) {
        if (entity instanceof Enemy enemy) {
            enemies.add(enemy);
        } else if (entity instanceof ShadowClone clone) {
            // Subscribing to the hero is part of "being in the world."
            // Doing it here means SpawnCloneEffect doesn't have to
            // remember to call attach() — it just calls spawnEntity.
            clone.attach();
            clones.add(clone);
        }
    }

    @Override
    public void removeMapObject(int tileX, int tileY) {
        if (currentMap != null) {
            currentMap.removeObject(tileX, tileY);
        }
    }

    @Override
    public void moveCharacter(Character character, double deltaTime) {
        movementManager.moveChar(character, deltaTime);
    }

    @Override
    public List<ShadowClone> getClones() {
        return clones;
    }

    @Override
    public List<Character> getPursueTargets() {
        List<Character> targets = new ArrayList<>();
        if (hero != null)
            targets.add(hero);
        targets.addAll(clones);
        return targets;
    }

    @Override
    public List<Hitbox> getHitboxes() {
        return hitboxes;
    }

    @Override
    public void spawnHitbox(Hitbox hitbox) {
        hitboxes.add(hitbox);
    }

    @Override
    public List<Character> getAllCharacters() {
        List<Character> all = new ArrayList<>();
        if (hero != null)
            all.add(hero);
        all.addAll(enemies);
        all.addAll(clones);
        return all;
    }

    private boolean gameWon = false;

    public boolean isGameWon() {
        return gameWon;
    }

    public void setGameWon(boolean gameWon) {
        this.gameWon = gameWon;
    }

    private void ensureFinishScrollExists(Map map) {

        List<Chest> chests = new ArrayList<>();

        GameObject[][] grid = map.getGrid();

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {

                if (grid[x][y] instanceof Chest chest) {
                    chests.add(chest);

                    for (Item item : chest.getItems()) {
                        if (item instanceof Scroll scroll &&
                                "finish_scroll".equals(scroll.getType())) {
                            return; // already exists
                        }
                    }
                }
            }
        }

        if (chests.isEmpty()) {
            return;
        }

        Random random = new Random();

        Chest selectedChest = chests.get(random.nextInt(chests.size()));

        Scroll finishScroll = (Scroll) gameObjectFactory.createObject("finish_scroll");

        selectedChest.getItems().add(finishScroll);

        System.out.println("Placed finish scroll in chest at (" + selectedChest.getTileX() + "," + selectedChest.getTileY() + ")");
    }
}
