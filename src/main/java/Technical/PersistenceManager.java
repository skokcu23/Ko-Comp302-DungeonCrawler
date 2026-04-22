package Technical;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import Domain.GameObject;
import Domain.GameObjectFactory;
import Domain.Map;

public class PersistenceManager {

    private GameObjectFactory gameObjectFactory;

    public PersistenceManager(GameObjectFactory gameObjectFactory) {
        this.gameObjectFactory = gameObjectFactory;
    }

    public void saveMap(Map map) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"width\": ").append(map.getWidth()).append(",\n");
        json.append("  \"height\": ").append(map.getHeight()).append(",\n");
        json.append("  \"objects\": [\n");

        boolean first = true;
        GameObject[][] grid = map.getGrid();

        for (int x = 0; x < GameConfig.MAP_DEFAULT_WIDTH; x++) {
            for (int y = 0; y < GameConfig.MAP_DEFAULT_HEIGHT; y++) {
                // Since the grid now holds GameObject directly, we check for null
                GameObject obj = grid[x][y];

                if (obj != null) {
                    if (!first) {
                        json.append(",\n");
                    }
                    json.append("    {");
                    json.append("\"name\": \"").append(obj.getName()).append("\", ");
                    json.append("\"type\": \"").append(obj.getType()).append("\", ");
                    json.append("\"x\": ").append(obj.getTileX()).append(", ");
                    json.append("\"y\": ").append(obj.getTileY());
                    json.append("}");
                    first = false;
                }
            }
        }

        json.append("\n  ]\n");
        json.append("}");

        String fileName = "map_save.json";
        writeJson(fileName, json.toString());
    }

    // From Diagram 2 (Save Map): writes the JSON data string to a file on disk
    public void writeJson(String fileName, String data) {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // From Diagram 3 (Load Map): loads a map from a JSON file
    // 1. Creates a new Map via the factory and initializes it
    // 2. Reads JSON data from file using readJson with the given mapId
    // 3. Uses the factory to create GameObjects from the parsed data
    // 4. Places the created objects on the map via placeItems
    // 5. Returns the fully loaded map
    public Map loadMap(String mapName) {
        Map map = gameObjectFactory.createMap();
        map.initializeEmptyMap();

        String mapData = readJson(mapName, 0);

        if (mapData != null) {
            List<GameObject> itemlist = gameObjectFactory.createObjects(mapData);
            map.placeItems(itemlist);
        }

        return map;
    }

    // From Diagram 3 (Load Map): reads the JSON content from the given file path
    public String readJson(String file, int mapId) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(file)));
            return content;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
