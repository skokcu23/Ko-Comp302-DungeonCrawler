package persistance;

import java.util.List;

/** Plain data holders used exclusively for Gson serialization. */
public class SaveDTOs {

    public static class SaveFileDTO {
        public String saveName;
        public String savedAt;
        public MapDTO map;
        public HeroDTO hero;
    }

    public static class MapDTO {
        public int width;
        public int height;
        public List<GameObjectDTO> objects;
    }

    public static class GameObjectDTO {
        public String name;
        public String type;
        public int x;
        public int y;

        // Chest-specific (null/empty for non-chests).
        public String lockId; // null = unlocked
        public List<GameObjectDTO> contents; // items inside the chest

        // Key-specific (null for non-keys).
        public String unlocks; // matches a chest's lockId
        // Searchable-specific.
        public boolean searched; // whether it's been searched (contents reuse `contents`)
    }

    public static class HeroDTO {
        public double x;
        public double y;
        public StatsDTO stats;
        public List<InventoryItemDTO> inventory;
    }

    public static class StatsDTO {
        public int hp;
        public int mana;
        public int str;
        public int def;
        public int energy;
    }

    public static class InventoryItemDTO {
        public String name;
        public String type;
        /** True if this item was equipped (weapon, armor, or ring) when saved. */
        public boolean equipped;
    }
}