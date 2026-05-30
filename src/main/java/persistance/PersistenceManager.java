package persistance;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import config.GameConfig;
import domain.character.Hero;
import domain.character.Stats;
import domain.gameobjects.GameObject;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.world.Map;
import factory.GameObjectFactory;
import persistance.SaveDTOs.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PersistenceManager {

    private static final String SAVES_DIR = "saves";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final GameObjectFactory gameObjectFactory;

    public PersistenceManager(GameObjectFactory gameObjectFactory) {
        this.gameObjectFactory = gameObjectFactory;
        new File(SAVES_DIR).mkdirs(); // create /saves if missing
    }

    // ─── Save ─────────────────────────────────────────────────────────────────

    public void saveGame(Map map, Hero hero, String saveName) {
        SaveFileDTO dto = new SaveFileDTO();
        dto.saveName = saveName;
        dto.savedAt = LocalDateTime.now().format(FORMATTER);
        dto.map = toMapDTO(map);
        dto.hero = toHeroDTO(hero);

        String json = gson.toJson(dto);
        String filePath = SAVES_DIR + File.separator + saveName + ".json";

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private MapDTO toMapDTO(Map map) {
        MapDTO dto = new MapDTO();
        dto.width = map.getWidth();
        dto.height = map.getHeight();
        dto.objects = new ArrayList<>();

        GameObject[][] grid = map.getGrid();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                GameObject obj = grid[x][y];
                if (obj != null) {
                    GameObjectDTO objDTO = new GameObjectDTO();
                    objDTO.name = obj.getName();
                    objDTO.type = obj.getType();
                    objDTO.x = obj.getTileX();
                    objDTO.y = obj.getTileY();
                    dto.objects.add(objDTO);
                }
            }
        }
        return dto;
    }

    private HeroDTO toHeroDTO(Hero hero) {
        HeroDTO dto = new HeroDTO();
        dto.x = hero.getX();
        dto.y = hero.getY();

        // Stats
        Stats stats = hero.getStats();
        StatsDTO sDTO = new StatsDTO();
        sDTO.hp = stats.getHp();
        sDTO.mana = stats.getMana();
        sDTO.str = stats.getStr();
        sDTO.def = stats.getDef();
        sDTO.energy = stats.getEnergy();
        dto.stats = sDTO;

        // Inventory
        dto.inventory = new ArrayList<>();
        Inventory inv = hero.getInventory();
        for (Item item : inv.getItems()) {
            InventoryItemDTO iDTO = new InventoryItemDTO();
            iDTO.name = item.getName();
            iDTO.type = item.getType();
            dto.inventory.add(iDTO);
        }

        return dto;
    }

    // ─── Load ─────────────────────────────────────────────────────────────────

    public SaveData loadGame(String filePath) {
        String json = readFile(filePath);
        if (json == null)
            return null;

        SaveFileDTO dto = gson.fromJson(json, SaveFileDTO.class);

        Map map = buildMap(dto.map);
        Hero hero = buildHero(dto.hero);

        return new SaveData(map, hero);
    }

    private Map buildMap(MapDTO dto) {
        Map map = gameObjectFactory.createMap();

        if (dto == null || dto.objects == null)
            return map;

        List<GameObject> objects = new ArrayList<>();
        for (GameObjectDTO objDTO : dto.objects) {
            GameObject obj = gameObjectFactory.createObject(objDTO.type);
            obj.setName(objDTO.name);
            obj.setTileX(objDTO.x);
            obj.setTileY(objDTO.y);
            objects.add(obj);
        }

        map.placeItems(objects);
        return map;
    }

    private Hero buildHero(HeroDTO dto) {
        Hero hero = new Hero();
        if (dto == null)
            return hero;

        hero.setX(dto.x);
        hero.setY(dto.y);

        if (dto.stats != null) {
            Stats stats = hero.getStats();
            if (stats == null) { // ← Hero/Character never initializes Stats
                stats = new Stats();
                hero.setStats(stats);
            }
            stats.setHp(dto.stats.hp);
            stats.setMana(dto.stats.mana);
            stats.setStr(dto.stats.str);
            stats.setDef(dto.stats.def);
            stats.setEnergy(dto.stats.energy);
        }

        if (dto.inventory != null) {
            for (InventoryItemDTO iDTO : dto.inventory) {
                GameObject obj = gameObjectFactory.createObject(iDTO.type);
                if (obj instanceof Item item) {
                    item.setName(iDTO.name);
                    hero.placeInventory(item);
                }
            }
        }

        return hero;
    }
    // ─── Save file listing (for LoadGameScreen) ───────────────────────────────

    public File[] listSaveFiles() {
        File dir = new File(SAVES_DIR);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        return files != null ? files : new File[0];
    }

    public SaveMetadata readMetadata(File file) {
        String json = readFile(file.getPath());
        if (json == null)
            return null;

        // Only parse the top-level fields — fast, no need to parse full state
        SaveFileDTO dto = gson.fromJson(json, SaveFileDTO.class);
        return new SaveMetadata(dto.saveName, dto.savedAt, file.getPath());
    }

    // ─── Legacy map-only load (keep for startGame compatibility) ──────────────

    public Map loadMap(String mapName) {
        Map map = gameObjectFactory.createMap();
        map.initializeEmptyMap();

        // If the caller didn't pass a full path, assume it's in maps/ folder.
        String resolvedPath = mapName.contains(File.separator)
                ? mapName
                : "maps" + File.separator + (mapName.endsWith(".json") ? mapName : mapName + ".json");

        String json = readFile(resolvedPath);
        if (json != null) {
            List<GameObject> items = gameObjectFactory.createObjects(json);
            map.placeItems(items);
        }

        return map;
    }

    public void saveMap(Map map) {
        saveMap(map, GameConfig.DEFAULT_SAVE_FILE_NAME);
    }

    public void saveMap(Map map, String name) {
        MapDTO dto = toMapDTO(map);
        String json = gson.toJson(dto);

        // Ensure the maps folder exists.
        java.io.File mapsDir = new java.io.File("maps");
        if (!mapsDir.exists()) {
            mapsDir.mkdirs();
        }

        // Append .json if not already present.
        String filename = name.endsWith(".json") ? name : name + ".json";
        String path = "maps" + File.separator + filename;

        try (FileWriter writer = new FileWriter(path)) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private String readFile(String path) {
        try {
            return new String(Files.readAllBytes(Paths.get(path)));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ─── Data holders ─────────────────────────────────────────────────────────

    public record SaveData(Map map, Hero hero) {
    }

    public record SaveMetadata(String saveName, String savedAt, String filePath) {
    }
}