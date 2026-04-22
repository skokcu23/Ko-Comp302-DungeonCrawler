package Controller;

import java.awt.event.KeyEvent;
import java.util.Set;
import java.util.List;
import java.util.Set;

import Domain.Action;
import Domain.CharacterFactory;
import Domain.Chest;
import Domain.GameObject;
import Domain.GameObjectFactory;
import Domain.Hero;
import Domain.Item;
import Domain.Map;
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

    // The currently selected/clicked object — set by clickObject, used by
    // clickOpen, clickEat
    private GameObject selectedObject;

    public PlayManager() {
        this.gameObjectFactory = new GameObjectFactory();
        this.persistenceManager = new PersistenceManager(gameObjectFactory);
        this.characterFactory = new CharacterFactory();
        this.movementManager = new MovementManager();
    }

    // ========================
    // Diagram 3 — Load Map
    // ========================

    // Called by anonymous to load a previously saved map
    // Delegates to persistenceManager.loadMap which creates, initializes, reads
    // JSON,
    // creates objects via factory, and places them on the map
    // Also updates movementManager's map reference
    public void requestLoad(String mapName) {
        Map loadedMap = persistenceManager.loadMap(mapName);
        this.currentMap = loadedMap;
        this.movementManager.setMap(currentMap);
    }

    // ========================
    // Diagram 5 — Start GamePlay
    // ========================

    // Called by anonymous with a mapID
    // 1. Initializes characters via CharacterFactory (creates Hero with stats)
    // 2. Loads the specified map using the Load Map sequence
    // 3. Places characters on the map at random empty positions
    // 4. Extracts the Hero reference from placed characters
    // 5. Updates movementManager's map reference
    // 6. Calls startGamePlay() to begin the game loop
    public void startGame(int mapID) {
        List<Character> characters = characterFactory.initializeCharacters();

        this.currentMap = persistenceManager.loadMap(String.valueOf(mapID));

        currentMap.placeCharacter(characters);

        for (Character character : characters) {
            if (character instanceof Hero) {
                this.hero = (Hero) character;
                break;
            }
        }

        this.movementManager.setMap(currentMap);

        startGamePlay();
    }

    // Begins the gameplay loop — sets up game timer, enables input, starts enemy
    // spawns
    public void startGamePlay() {
        // TODO: start game loop (render loop, input handling, enemy spawn timer every
        // 9s)
    }

    // ========================
    // Diagram 6 — Move Hero (REWRITTEN for free movement)
    // ========================

    // NEW: main game update, called every frame
    public void moveHero(double deltaTime) {
        if (hero == null || currentMap == null)
            return;

        // Move hero
        movementManager.moveChar(hero, deltaTime);

    }
    // ========================
    // Diagram 7 — Display (CHANGED: pixel input → tile lookup)
    // ========================

    // CHANGED: x, y are now pixel coordinates from mouse click
    // Converts to tile coordinates, then checks interaction range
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
            double objPixelX = Map.tileToPixelCenter(tileX);
            double objPixelY = Map.tileToPixelCenter(tileY);
            if (objPixelX > GameConfig.INTERACTION_RANGE || objPixelY > GameConfig.INTERACTION_RANGE) {
                this.selectedObject = null;
                return null; // too far away
            }
        }

        GameObject object = currentMap.getObject(tileX, tileY);
        this.selectedObject = object;

        List<Action> actionList = object.getInteractions();
        return actionList;
    }

    // ========================
    // Diagram 8 — Pick an Item (CHANGED: pixel input)
    // ========================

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

    // ========================
    // Diagram 9 — Open Container
    // ========================

    // Called when the player chooses the OPEN action on a selected container
    // Uses the selectedObject set by clickObject
    // Calls getItems() on the container (Chest) to retrieve its contents
    // Returns the item list so the UI can display the container contents
    public List<Item> clickOpen() {
        if (selectedObject == null || !(selectedObject instanceof Chest)) {
            return null;
        }

        Chest chest = (Chest) selectedObject;
        List<Item> itemList = chest.getItems();
        return itemList;
    }

    // ========================
    // Diagram 10 — Eat Item
    // ========================

    // Called when the player chooses the EAT action on a selected item
    // Uses the selectedObject set by clickObject (can also be an inventory item)
    // 1. Gets the item's stats via getStats()
    // 2. Pipes those stats to hero.updateStats() to apply the effect
    // 3. If successful, removes the consumed item from inventory (consumable)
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
}
