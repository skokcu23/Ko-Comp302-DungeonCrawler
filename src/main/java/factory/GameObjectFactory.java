package factory;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;
import domain.action.Actions;
import domain.character.Stats;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Item;
import domain.gameobjects.Obstacle;
import domain.gameobjects.Storage;
import domain.world.Map;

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

            case "chest":
                object = new Chest(type);
                break;

            case "crate":
                object = new Storage(type);
                break;

            case "potion":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                object.addAction(Actions.EAT); // NEW
                // Set heal amount via stats.hp
                Stats potionStats = new Stats();
                potionStats.setHp(GameConfig.POTION_HEAL_AMOUNT); // add this constant, e.g. 5
                ((Item) object).setStats(potionStats);
                break;
            case "food":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                object.addAction(Actions.EAT);
                Stats foodStats = new Stats();
                foodStats.setEnergy(GameConfig.FOOD_ENERGY_AMOUNT); // e.g. 10
                ((Item) object).setStats(foodStats);
                break;

            case "key":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                break;

            case "gem":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                break;

            case "sword":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                object.addAction(Actions.EQUIP);
                Stats swordStats = new Stats();
                swordStats.setStr(GameConfig.SWORD_ATK);
                ((Item) object).setStats(swordStats);
                break;

            case "bow":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                object.addAction(Actions.EQUIP);
                Stats bowStats = new Stats();
                bowStats.setStr(GameConfig.BOW_ATK);
                ((Item) object).setStats(bowStats);
                break;

            case "armor":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                break;

            case "ring":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                break;

            case "scroll":
                object = new Item(type);
                object.addAction(Actions.TAKE);
                object.addAction(Actions.READ_SHADOW_SCROLL); // NEW
                break;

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
