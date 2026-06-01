package persistance;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import domain.character.Hero;
import domain.character.Stats;
import domain.gameobjects.Armor;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.gameobjects.Key;
import domain.gameobjects.Ring;
import domain.gameobjects.SearchableLocation;
import domain.gameobjects.Weapon;
import domain.world.Map;
import factory.GameObjectFactory;
import persistance.SaveDTOs.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * JSON-based persistence for the game.
 *
 * Two distinct storage paths:
 * - maps/ : Map designs (static content only — what the level editor
 * produces). Schema: MapDTO. File extension: .map.json
 * - saves/ : Full game-state saves (map + hero + inventory). Schema:
 * SaveFileDTO. File extension: .save.json
 *
 * The two folders are kept separate so the "Load Map" file picker in
 * design mode never lists game-state saves, and vice versa.
 *
 * Phase I only writes to maps/. The saves/ infrastructure is preserved
 * for Phase II (when full game-state saves are required).
 */
public class PersistenceManager {

    public static final String MAPS_DIR = "maps";
    public static final String SAVES_DIR = "saves";

    public static final String MAP_EXTENSION = ".map.json";
    public static final String SAVE_EXTENSION = ".save.json";

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final GameObjectFactory gameObjectFactory;

    public PersistenceManager(GameObjectFactory gameObjectFactory) {
        this.gameObjectFactory = gameObjectFactory;
        new File(MAPS_DIR).mkdirs();
        new File(SAVES_DIR).mkdirs();
    }

    // ─── Map design save/load ─────────────────────────────────────────────────

    /**
     * Writes the map's static content (objects, dimensions) under
     * maps/{name}.map.json. Hero, enemies, and runtime state are NOT
     * saved — those are not part of a map design.
     */
    public void saveMap(Map map, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Map name cannot be empty");
        }
        MapDTO dto = toMapDTO(map);
        String json = gson.toJson(dto);
        String filePath = mapPath(name);

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Reads a map design previously saved via saveMap. Returns an empty
     * (but initialized) Map if the file is missing or unreadable, so
     * callers don't have to null-check.
     */
    public Map loadMap(String name) {
        Map map = gameObjectFactory.createMap();
        map.initializeEmptyMap();

        String json = readFile(mapPath(name));
        if (json == null)
            return map;

        MapDTO dto = gson.fromJson(json, MapDTO.class);
        return rebuildMapFromDTO(dto);
    }

    /**
     * Rebuilds a Map from its DTO. Single source of truth for turning
     * serialized objects back into live ones — used by both map-design
     * loads (loadMap) and full game-state loads (loadGame). Restores chest
     * lock state, chest contents, and key bindings.
     */
    private Map rebuildMapFromDTO(MapDTO dto) {
        Map map = gameObjectFactory.createMap();
        map.initializeEmptyMap();
        if (dto == null || dto.objects == null)
            return map;

        for (GameObjectDTO objDTO : dto.objects) {
            GameObject obj = buildObject(objDTO);
            if (obj == null)
                continue;
            obj.setTileX(objDTO.x);
            obj.setTileY(objDTO.y);
            map.addObject(obj);
        }
        return map;
    }

    private GameObject buildObject(GameObjectDTO dto) {
        GameObject obj = gameObjectFactory.createObject(dto.type);
        if (obj == null)
            return null;
        if (dto.name != null)
            obj.setName(dto.name);

        if (obj instanceof Chest chest) {
            if (dto.lockId != null && !dto.lockId.isEmpty()) {
                chest.setLockId(dto.lockId);
            }
            if (dto.contents != null) {
                for (GameObjectDTO itemDTO : dto.contents) {
                    GameObject inner = buildObject(itemDTO);
                    if (inner instanceof Item item) {
                        chest.getItems().add(item);
                    }
                }
            }
        }
        if (obj instanceof SearchableLocation loc) {
            loc.setSearched(dto.searched);
            if (dto.contents != null) {
                for (GameObjectDTO itemDTO : dto.contents) {
                    GameObject inner = buildObject(itemDTO);
                    if (inner instanceof Item item) {
                        loc.getItems().add(item);
                    }
                }
            }
        }
        if (obj instanceof Key key && dto.unlocks != null && !dto.unlocks.isEmpty()) {
            key.setUnlocks(dto.unlocks);
        }
        return obj;
    }

    /** Lists available map designs (just names, no extension or path). */
    public List<String> listMapDesigns() {
        File dir = new File(MAPS_DIR);
        File[] files = dir.listFiles((d, n) -> n.endsWith(MAP_EXTENSION));
        if (files == null)
            return new ArrayList<>();

        List<File> sorted = new ArrayList<>();
        for (File f : files)
            sorted.add(f);
        sorted.sort(Comparator.comparingLong(File::lastModified).reversed());

        List<String> names = new ArrayList<>();
        for (File f : sorted) {
            String name = f.getName();
            names.add(name.substring(0, name.length() - MAP_EXTENSION.length()));
        }
        return names;
    }

    /** True if a map design with the given name exists. */
    public boolean mapExists(String name) {
        return new File(mapPath(name)).exists();
    }

    /** Deletes a saved map design. Returns true on success. */
    public boolean deleteMap(String name) {
        return new File(mapPath(name)).delete();
    }

    // ─── Full game-state save/load (Phase II infrastructure) ──────────────────
    //
    // These save the complete runtime state: map content, hero stats,
    // hero inventory. Used for resume-where-you-left-off saves. Phase I
    // doesn't expose these to the user but the methods are kept for
    // when the in-game save button is wired up.

    public void saveGame(Map map, Hero hero, String saveName) {
        if (saveName == null || saveName.isBlank()) {
            throw new IllegalArgumentException("Save name cannot be empty");
        }
        SaveFileDTO dto = new SaveFileDTO();
        dto.saveName = saveName;
        dto.savedAt = LocalDateTime.now().format(FORMATTER);
        dto.map = toMapDTO(map);
        dto.hero = toHeroDTO(hero);

        String json = gson.toJson(dto);
        String filePath = savePath(saveName);

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public SaveData loadGame(String saveName) {
        String json = readFile(savePath(saveName));
        if (json == null)
            return null;

        SaveFileDTO dto = gson.fromJson(json, SaveFileDTO.class);
        Map map = buildMap(dto.map);
        Hero hero = buildHero(dto.hero);
        return new SaveData(map, hero);
    }

    public List<String> listGameSaves() {
        File dir = new File(SAVES_DIR);
        File[] files = dir.listFiles((d, n) -> n.endsWith(SAVE_EXTENSION));
        if (files == null)
            return new ArrayList<>();

        List<File> sorted = new ArrayList<>();
        for (File f : files)
            sorted.add(f);
        sorted.sort(Comparator.comparingLong(File::lastModified).reversed());

        List<String> names = new ArrayList<>();
        for (File f : sorted) {
            String name = f.getName();
            names.add(name.substring(0, name.length() - SAVE_EXTENSION.length()));
        }
        return names;
    }

    public boolean gameSaveExists(String name) {
        return new File(savePath(name)).exists();
    }

    public boolean deleteGameSave(String name) {
        return new File(savePath(name)).delete();
    }

    // ─── Path helpers ─────────────────────────────────────────────────────────

    private String mapPath(String name) {
        String filename = name.endsWith(MAP_EXTENSION) ? name : name + MAP_EXTENSION;
        return MAPS_DIR + File.separator + filename;
    }

    private String savePath(String name) {
        String filename = name.endsWith(SAVE_EXTENSION) ? name : name + SAVE_EXTENSION;
        return SAVES_DIR + File.separator + filename;
    }

    // ─── DTO conversion (shared between map-only and full-save paths) ─────────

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
                    dto.objects.add(toObjectDTO(obj));
                }
            }
        }
        return dto;
    }

    /**
     * Converts a single game object to its DTO. Captures chest lock state
     * and contents, and key bindings, so a saved map reconstructs exactly.
     * Recurses for chest contents (items inside a chest are themselves
     * GameObjectDTOs).
     */
    private GameObjectDTO toObjectDTO(GameObject obj) {
        GameObjectDTO dto = new GameObjectDTO();
        dto.name = obj.getName();
        dto.type = obj.getType();
        dto.x = obj.getTileX();
        dto.y = obj.getTileY();

        if (obj instanceof Chest chest) {
            dto.lockId = chest.getLockId(); // null if unlocked — fine
            dto.contents = new ArrayList<>();
            for (Item item : chest.getItems()) {
                dto.contents.add(toObjectDTO(item));
            }
        }
        if (obj instanceof SearchableLocation loc) {
            dto.searched = loc.isSearched();
            dto.contents = new ArrayList<>();
            for (Item item : loc.getItems()) {
                dto.contents.add(toObjectDTO(item));
            }
        }
        if (obj instanceof Key key) {
            dto.unlocks = key.getUnlocks();
        }
        return dto;
    }

    private HeroDTO toHeroDTO(Hero hero) {
        HeroDTO dto = new HeroDTO();
        dto.x = hero.getX();
        dto.y = hero.getY();

        Stats stats = hero.getStats();
        StatsDTO sDTO = new StatsDTO();
        sDTO.hp = stats.getHp();
        sDTO.mana = stats.getMana();
        sDTO.str = stats.getStr();
        sDTO.def = stats.getDef();
        sDTO.energy = stats.getEnergy();
        dto.stats = sDTO;

        dto.inventory = new ArrayList<>();
        Inventory inv = hero.getInventory();
        for (Item item : inv.getItems()) {
            InventoryItemDTO iDTO = new InventoryItemDTO();
            iDTO.name = item.getName();
            iDTO.type = item.getType();
            iDTO.equipped = (item == hero.getEquippedWeapon())
                    || (item == hero.getEquippedArmor())
                    || (item == hero.getEquippedRing());
            dto.inventory.add(iDTO);
        }

        return dto;
    }

    private Map buildMap(MapDTO dto) {
        return rebuildMapFromDTO(dto);
    }

    private Hero buildHero(HeroDTO dto) {
        if (dto == null)
            return null;

        Hero hero = new Hero();

        hero.setX(dto.x);
        hero.setY(dto.y);

        if (dto.stats != null) {
            Stats stats = new Stats();
            stats.setHp(dto.stats.hp);
            stats.setMana(dto.stats.mana);
            stats.setStr(dto.stats.str);
            stats.setDef(dto.stats.def);
            stats.setEnergy(dto.stats.energy);
            hero.setStats(stats);
        }

        if (dto.inventory != null) {
            for (InventoryItemDTO iDTO : dto.inventory) {
                GameObject obj = gameObjectFactory.createObject(iDTO.type);
                if (!(obj instanceof Item item)) {
                    System.err.println("PersistenceManager: unknown item type '" + iDTO.type + "' — skipped on load");
                    continue;
                }
                if (iDTO.name != null)
                    item.setName(iDTO.name);
                hero.getInventory().addItem(item);
                // Restore equipped state
                if (iDTO.equipped) {
                    if (item instanceof Weapon w)
                        hero.setEquippedWeapon(w);
                    else if (item instanceof Armor a)
                        hero.setEquippedArmor(a);
                    else if (item instanceof Ring r)
                        hero.setEquippedRing(r);
                }
            }
        }

        return hero;
    }

    private String readFile(String path) {
        try {
            return new String(Files.readAllBytes(Paths.get(path)));
        } catch (IOException e) {
            return null;
        }
    }

    // ─── Data holders ─────────────────────────────────────────────────────────

    public record SaveData(Map map, Hero hero) {
    }

    public record SaveMetadata(String saveName, String savedAt, String filePath) {
    }
}