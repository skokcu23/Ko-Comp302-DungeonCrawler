package Domain;

import java.util.ArrayList;
import java.util.List;

import Controller.PlayManager;
import Technical.GameConfig;

public class GameObjectFactory {
    private final PlayManager playManager;

    public GameObjectFactory(PlayManager playManager) {
        this.playManager = playManager;
    }

    // From Diagram 1 (Design Map): creates a new Map instance
    public Map createMap() {
        Map map = new Map();
        return map;
    }

    // From Diagram 1 (Design Map): creates a GameObject based on the given type
    // string
    // The type determines which subclass to instantiate
    public GameObject createObject(String type, int tileX, int tileY) {
        GameObject object;
        List<Action> actionList = new ArrayList<>();

        switch (type) {
            case "wall":
            case "column":
                object = new Obstacle();
                object.setName(type);
                object.setType(type);
                break;

            case "chest":        
                actionList.clear();
                actionList.add("open");
                object = new Chest(actionList);
                object.setName(type);
                object.setType(type);
                break;

            case "crate":
                object = new Storage();
                object.setName(type);
                object.setType(type);
                break;

            case "potion":
                actionList.clear();
                actionList.add("drink");
                actionList.add(new Action("take", () -> playManager.takeItem(tileX * GameConfig.TILE_SIZE, tileY * GameConfig.TILE_SIZE)));
                object.setName(type);
                object.setType(type);
                break;

            case "food":
                actionList.clear();
                actionList.add("eat");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;

            case "key":
                actionList.clear();
                actionList.add("use");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
            case "gem":
                actionList.clear();
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
            case "sword":
                actionList.clear();
                actionList.add("equip");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
            case "armor":
                actionList.clear();
                actionList.add("equip");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
            case "ring":
                actionList.clear();
                actionList.add("equip");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
            case "scroll":
                actionList.clear();
                actionList.add("read");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
            case "bow":
                actionList.clear();
                actionList.add("equip");
                actionList.add("take");
                object = new Item(actionList);
                object.setName(type);
                object.setType(type);
                break;
                
            default:
                object = new GameObject();
                object.setName(type);
                object.setType(type);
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
