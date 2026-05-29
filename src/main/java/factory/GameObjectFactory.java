package factory;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;
import domain.action.Actions;
import domain.action.CompositeAction;
import domain.action.effects.OpenContainerEffect;
import domain.action.effects.UnlockChestEffect;
import domain.character.Stats;
import domain.gameobjects.Armor;
import domain.gameobjects.Chest;
import domain.gameobjects.Consumable;
import domain.gameobjects.GameObject;
import domain.gameobjects.GenericItem;
import domain.gameobjects.Key;
import domain.gameobjects.MeleeWeapon;
import domain.gameobjects.Obstacle;
import domain.gameobjects.RangedWeapon;
import domain.gameobjects.Ring;
import domain.gameobjects.Scroll;
import domain.gameobjects.Storage;
import domain.world.Map;
import domain.action.effects.UnlockChestEffect;

public class GameObjectFactory {

    public GameObjectFactory() {
    }

    // From Diagram 1 (Design Map): creates a new Map instance
    public Map createMap() {
        Map map = new Map();
        return map;
    }

    // From Diagram 1 (Design Map): creates a GameObject based on the given type
    // string
    // The type determines which subclass to instantiate
    public GameObject createObject(String type) {
        GameObject object;

        switch (type) {
            case "wall":
                object = new Obstacle(type);
                break;

            case "column":
                object = new Obstacle(type);
                break;

            case "chest": {
                Chest chest = new Chest(type);
                // "unlock" fires only when chest is locked AND hero has the right key
                chest.addAction(new CompositeAction(
                        "unlock",
                        List.of(new UnlockChestEffect())));
                // "open" fires only when chest is NOT locked
                chest.addAction(new CompositeAction(
                        "open",
                        List.of(new OpenContainerEffect())));
                object = chest;
                break;
            }

            case "crate":
                object = new Storage(type);
                break;

            case "candle":
                object = new Obstacle(type); // non-walkable decorative tile
                break;

            case "potion": {
                Consumable potion = new Consumable(type);
                potion.addAction(Actions.TAKE);
                potion.addAction(Actions.EAT);
                Stats heal = new Stats();
                heal.setHp(GameConfig.POTION_HEAL_AMOUNT);
                potion.setRestoreStats(heal);
                object = potion;
                break;
            }

            case "food": {
                Consumable food = new Consumable(type);
                food.addAction(Actions.TAKE);
                food.addAction(Actions.EAT);
                Stats nourish = new Stats();
                nourish.setEnergy(GameConfig.FOOD_ENERGY_AMOUNT);
                food.setRestoreStats(nourish);
                object = food;
                break;
            }

            case "key":
                object = new Key(type);
                object.addAction(Actions.TAKE);
                break;

            case "gem":
                object = new GenericItem(type);
                object.addAction(Actions.TAKE);
                break;

            case "sword": {
                MeleeWeapon sword = new MeleeWeapon(
                        type,
                        GameConfig.SWORD_ATK,
                        GameConfig.SWORD_COOLDOWN_SECONDS);
                sword.addAction(Actions.TAKE);
                sword.addAction(Actions.EQUIP);
                sword.addAction(Actions.UNEQUIP);
                object = sword;
                break;
            }

            case "bow": {
                RangedWeapon bow = new RangedWeapon(
                        type,
                        GameConfig.BOW_ATK,
                        GameConfig.BOW_COOLDOWN_SECONDS,
                        GameConfig.BOW_PROJECTILE_SPEED,
                        GameConfig.BOW_MAX_RANGE);
                bow.addAction(Actions.TAKE);
                bow.addAction(Actions.EQUIP);
                bow.addAction(Actions.UNEQUIP);
                object = bow;
                break;
            }

            case "armor": {
                // Armor stays in inventory when equipped; swapping removes old DEF bonus.
                Armor armor = new Armor(type, GameConfig.ARMOR_DEF_BONUS);
                armor.addAction(Actions.TAKE);
                armor.addAction(Actions.EQUIP_ARMOR);
                armor.addAction(Actions.UNEQUIP);
                object = armor;
                break;
            }

            case "ring": {
                // Ring stays in inventory when equipped; swapping removes old STR bonus.
                Ring ring = new Ring(type, GameConfig.RING_STR_BONUS);
                ring.addAction(Actions.TAKE);
                ring.addAction(Actions.EQUIP_RING);
                ring.addAction(Actions.UNEQUIP);
                object = ring;
                break;
            }

            case "scroll": {
                Scroll scroll = new Scroll(type);
                scroll.addAction(Actions.TAKE);
                scroll.addAction(Actions.READ_SHADOW_SCROLL);
                object = scroll;
                break;
            }

            default:
                object = new GameObject();
                break;
        }

        return object;
    }

    // From Diagram 3 (Load Map): parses JSON mapData string and creates GameObjects
    // Reads each object entry from the JSON "objects" array,
    // extracts name, type, x, y and uses createObject to build the proper subclass
    public List<GameObject> createObjects(String mapData) {
        List<GameObject> itemlist = new ArrayList<>();

        // Find the "objects" array in the JSON
        int objectsStart = mapData.indexOf("\"objects\"");
        if (objectsStart == -1) {
            return itemlist;
        }

        // Extract each object block between { }
        int searchFrom = objectsStart;
        while (true) {
            int blockStart = mapData.indexOf("{", searchFrom + 1);
            int arrayEnd = mapData.indexOf("]", objectsStart);

            if (blockStart == -1 || blockStart > arrayEnd) {
                break;
            }

            int blockEnd = mapData.indexOf("}", blockStart);
            if (blockEnd == -1) {
                break;
            }

            String block = mapData.substring(blockStart + 1, blockEnd);

            String name = extractJsonStringValue(block, "name");
            String type = extractJsonStringValue(block, "type");
            int x = extractJsonIntValue(block, "x");
            int y = extractJsonIntValue(block, "y");

            GameObject obj = createObject(type);
            obj.setName(name);
            obj.setTileX(x);
            obj.setTileY(y);

            // Wire up lockId for chests
            if (obj instanceof Chest chest) {
                String lockId = extractJsonStringValue(block, "lockId");
                if (!lockId.isEmpty())
                    chest.setLockId(lockId);
            }

            // Wire up unlocks for keys
            if (obj instanceof Key key) {
                String unlocks = extractJsonStringValue(block, "unlocks");
                if (!unlocks.isEmpty())
                    key.setUnlocks(unlocks);
            }

            itemlist.add(obj);

            searchFrom = blockEnd;
        }

        return itemlist;
    }

    // Helper: extracts a string value for a given key from a JSON block
    private String extractJsonStringValue(String block, String key) {
        String search = "\"" + key + "\": \"";
        int start = block.indexOf(search);
        if (start == -1) {
            return "";
        }
        start += search.length();
        int end = block.indexOf("\"", start);
        return block.substring(start, end);
    }

    // Helper: extracts an integer value for a given key from a JSON block
    private int extractJsonIntValue(String block, String key) {
        String search = "\"" + key + "\": ";
        int start = block.indexOf(search);
        if (start == -1) {
            return 0;
        }
        start += search.length();
        int end = start;
        while (end < block.length() && (java.lang.Character.isDigit(block.charAt(end)) || block.charAt(end) == '-')) {
            end++;
        }
        return Integer.parseInt(block.substring(start, end));
    }

    // From Diagram 4 (Randomly Place Items): creates n random items
    // Each item gets a random type from the available item types
    // and random but sensible stats (ATK for weapons, DEF for armors, etc.)
    public List<GameObject> createRandomItem(int n) {
        List<GameObject> items = new ArrayList<>();
        String[] itemTypes = GameConfig.ITEM_TYPES;
        java.util.Random random = new java.util.Random();

        for (int i = 0; i < n; i++) {
            String type = itemTypes[random.nextInt(itemTypes.length)];
            GameObject item = createObject(type);
            items.add(item);
        }

        return items;
    }
}
