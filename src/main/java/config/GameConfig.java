package config;

/**
 * Global configuration class that holds all game constants in one place.
 * Any magic number or hardcoded value used across the codebase should be
 * defined here.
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
    // Hero Stats
    // ========================
    public static final int HERO_STARTING_HP = 50;
    public static final int HERO_STARTING_MANA = 80;
    public static final int HERO_STARTING_DEF = 2;
    public static final int HERO_STARTING_ENERGY = 100;
    public static final int HERO_MIN_STR = 8;
    public static final int HERO_MAX_STR = 15;
    public static final double ENERGY_DRAIN_PER_SECOND = 0.5;

    // ========================
    // Inventory
    // ========================
    public static final int INVENTORY_MAX_SIZE = 16; // 4 rows x 4 columns

    // ========================
    // Persistence / Save Files
    // ========================
    public static final String DEFAULT_SAVE_FILE_NAME = "map_save.json";

    // ========================
    // Enemy Spawn Settings
    // ========================
    public static final int ENEMY_SPAWN_INTERVAL_SECONDS = 9;
    public static final int MAX_ENEMIES_ON_FLOOR = 5;
    public static final double KNIGHT_SPAWN_CHANCE = 1.00;
    public static final double SORCERER_SPAWN_CHANCE = 0.00;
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
    public static final int SORCERER_PROJECTILE_DAMAGE = 2;
    public static final int SORCERER_PROJECTILE_INTERVAL_SECONDS = 5;
    public static final int SORCERER_TELEPORT_INTERVAL_SECONDS = 7;
    public static final double SORCERER_TELEPORT_CHANCE = 0.50;
    public static final int SORCERER_ATTACK_RANGE = 8;

    // ========================
    // Container Random Fill
    // ========================
    public static final int CONTAINER_FILL_THRESHOLD = 8; // roll 8+ on 1-10 to add item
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
    // Interaction (NEW)
    // ========================
    public static final int INTERACTION_TILE_RANGE = 2;
    // =======================
    // Game Loop (NEW)
    // ========================
    public static final int TARGET_FPS = 60;
    public static final int FRAME_DELAY_MS = 1000 / TARGET_FPS; // ~16ms

    // =======================
    // Item Stats
    // ========================
    public static final int POTION_HEAL_AMOUNT = 5;
    public static final int SWORD_ATK = 5;
    public static final int BOW_ATK = 3;
    public static final int FOOD_ENERGY_AMOUNT = 5;
    public static final int ARMOR_DEF_BONUS = 2; // DEF added when armor is equipped
    public static final int RING_STR_BONUS = 2; // STR added when ring is equipped

    // =======================
    // Shadow scroll
    // ========================
    public static final double LIFETIME_SECONDS = 7;
    public static final int SHADOW_SCROLL_USE_COST = 15;

    public static final double SWORD_COOLDOWN_SECONDS = 0.6;
    public static final double BOW_COOLDOWN_SECONDS = 1.0;
    // === Combat ===
    public static final int UNARMED_ATK = 1;
    public static final int ATTACK_ENERGY_COST = 5;

    public static final double KNIGHT_ATTACK_COOLDOWN_SECONDS = 3;
    public static final int KNIGHT_BASE_ATK = 4;
    public static final double UNARMED_COOLDOWN_SECONDS = 1.0;

    // === Combat hitboxes ===
    public static final double MELEE_ARC_RADIUS = 1.6 * TILE_SIZE;
    public static final double MELEE_ARC_HALF_ANGLE_DEG = 50.0;
    public static final double MELEE_HITBOX_LIFETIME_SECONDS = 0.15;

    public static final double UNARMED_ARC_RADIUS = 1.0 * TILE_SIZE;

    public static final double KNIGHT_ARC_RADIUS = 1.4 * TILE_SIZE;

    public static final double PROJECTILE_HIT_RADIUS = 0.45 * TILE_SIZE;
    public static final double BOW_PROJECTILE_SPEED = 520.0;
    public static final double BOW_MAX_RANGE = 8 * TILE_SIZE;
}
