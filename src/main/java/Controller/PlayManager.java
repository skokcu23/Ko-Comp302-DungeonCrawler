package Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import Domain.Character;
import Domain.CharacterFactory;
import Domain.ClickResult;
import Domain.Enemy;
import Domain.GameObject;
import Domain.Hero;
import Domain.Item;
import Domain.Map;
import Domain.ShadowClone;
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
    private List<Enemy> enemies = new ArrayList<>();
    private InputHandler inputHandler;
    private List<ShadowClone> clones = new ArrayList<>(); // NEW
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
        this.updateManager = new EnemyUpdateManager(enemies, movementManager, this);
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

        // Capture intended velocity BEFORE collision processing.
        // This is what the clone (and any other motion observer) reacts to:
        // the hero's intent for this frame, not the realized motion.
        // See MotionObserver doc for why this distinction matters.
        hero.notifyMotion(hero.getVx(), hero.getVy(), deltaTime);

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

    public ClickResult clickObject(int mouseX, int mouseY) {
        int tileX = Map.pixelToTile(mouseX);
        int tileY = Map.pixelToTile(mouseY);

        GameObject object = currentMap.getObject(tileX, tileY);
        if (object == null) {
            return new ClickResult(null, null);
        }

        // Adjacency: hero must be within interaction range to invoke actions.
        // The 3x3 grid in the spec is INTERACTION_TILE_RANGE = 1.
        if (hero != null) {
            int dist = Math.max(
                    Math.abs(hero.getTileX() - tileX),
                    Math.abs(hero.getTileY() - tileY));
            if (dist > GameConfig.INTERACTION_TILE_RANGE) {
                return new ClickResult(null, null);
            }
        }

        return new ClickResult(object, object.getInteractions());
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
}
