package Technical;

/**
 * Global configuration class that holds all game constants in one place.
 * Any magic number or hardcoded value used across the codebase should be defined here.
 */
public final class GameConfig {

    private GameConfig() {
        // Prevent instantiation — use static fields only
    }

    // ========================
    // Map Settings
    // ========================
    public static final int MAP_DEFAULT_WIDTH = 32;
    public static final int MAP_DEFAULT_HEIGHT = 32;

    // ========================
    // Hero Starting Stats
    // ========================
    public static final int HERO_STARTING_HP = 17;
    public static final int HERO_STARTING_MANA = 80;
    public static final int HERO_STARTING_DEF = 2;
    public static final int HERO_STARTING_ENERGY = 100;
    public static final int HERO_MIN_STR = 8;
    public static final int HERO_MAX_STR = 15;

    // ========================
    // Inventory
    // ========================
    public static final int INVENTORY_MAX_SIZE = 8;  // 2 rows x 4 columns

    // ========================
    // Movement Directions
    // ========================
    public static final String DIRECTION_NORTH = "north";
    public static final String DIRECTION_SOUTH = "south";
    public static final String DIRECTION_EAST = "east";
    public static final String DIRECTION_WEST = "west";

    // ========================
    // Persistence / Save Files
    // ========================
    public static final String DEFAULT_SAVE_FILE_NAME = "map_save.json";

    // ========================
    // Enemy Spawn Settings
    // ========================
    public static final int ENEMY_SPAWN_INTERVAL_SECONDS = 9;
    public static final int MAX_ENEMIES_ON_FLOOR = 5;
    public static final double KNIGHT_SPAWN_CHANCE = 0.60;
    public static final double SORCERER_SPAWN_CHANCE = 0.30;
    public static final double NO_SPAWN_CHANCE = 0.10;

    // ========================
    // Knight Stats
    // ========================
    public static final int KNIGHT_STARTING_HP = 20;
    public static final int KNIGHT_DAMAGE = 4;
    public static final int KNIGHT_DEF = 1;
    public static final int KNIGHT_VISION_RANGE = 5;

    // ========================
    // Sorcerer Stats
    // ========================
    public static final int SORCERER_STARTING_HP = 10;
    public static final int SORCERER_PROJECTILE_DAMAGE = 8;
    public static final int SORCERER_PROJECTILE_INTERVAL_SECONDS = 5;
    public static final int SORCERER_TELEPORT_INTERVAL_SECONDS = 7;
    public static final double SORCERER_TELEPORT_CHANCE = 0.50;

    // ========================
    // Container Random Fill
    // ========================
    public static final int CONTAINER_FILL_THRESHOLD = 8;  // roll 8+ on 1-10 to add item
    public static final int CONTAINER_FILL_MAX_ROLL = 10;

    // ========================
    // Random Item Types (used by GameObjectFactory)
    // ========================
    public static final String[] ITEM_TYPES = {
        "potion", "key", "gem", "sword", "armor", "ring", "scroll", "bow", "food"
    };
    // ========================
    // Tile & Rendering Settings (NEW)
    // ========================
    public static final int TILE_SIZE = 32; // pixels per tile
    public static final int MAP_PIXEL_WIDTH = MAP_DEFAULT_WIDTH * TILE_SIZE; // 1024
    public static final int MAP_PIXEL_HEIGHT = MAP_DEFAULT_HEIGHT * TILE_SIZE; // 1024

    // ========================
    // Character Movement (NEW)
    // ========================
    public static final double HERO_SPEED = 180.0; // pixels per second
    public static final double ENEMY_SPEED = 100.0; // pixels per second
    public static final double DIAGONAL_FACTOR = 0.7071; // 1/sqrt(2)

    // ========================
    // Character Hitbox (NEW)
    // ========================
    public static final int HITBOX_WIDTH = 24; // slightly smaller than tile
    public static final int HITBOX_HEIGHT = 28;
    public static final int HITBOX_OFFSET_X = -12; // centered on character position
    public static final int HITBOX_OFFSET_Y = -14;

    // ========================
    // Interaction (NEW)
    // ========================
    public static final double INTERACTION_RANGE = 64.0; // pixels, ~2 tiles
    // ========================
    // Game Loop (NEW)
    // ========================
    public static final int TARGET_FPS = 60;
    public static final int FRAME_DELAY_MS = 1000 / TARGET_FPS; // ~16ms
}
