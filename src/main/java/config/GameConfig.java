package config;

/**
 * Global configuration for the entire game. All gameplay-affecting
 * constants live here so balance tuning happens in one place.
 *
 * UI-internal animation timings (e.g. attack swing animation duration,
 * damage number lifetime) live in their respective UI classes — they
 * are rendering details, not gameplay tuning.
 */
public final class GameConfig {

    private GameConfig() {
    }

    // =====================================================================
    // Map & Rendering
    // =====================================================================
    public static final int MAP_DEFAULT_WIDTH = 40;
    public static final int MAP_DEFAULT_HEIGHT = 26;
    public static final int TILE_SIZE = 32; // pixels per tile
    public static final int MAP_PIXEL_WIDTH = MAP_DEFAULT_WIDTH * TILE_SIZE;
    public static final int MAP_PIXEL_HEIGHT = MAP_DEFAULT_HEIGHT * TILE_SIZE;

    /** Width of the HUD sidebar. Shared across all screens that render the HUD. */
    public static final int HUD_WIDTH = 200;

    // =====================================================================
    // Game Loop
    // =====================================================================
    public static final int TARGET_FPS = 60;
    public static final int FRAME_DELAY_MS = 1000 / TARGET_FPS; // ~16ms

    // =====================================================================
    // Hero
    // =====================================================================
    public static final int HERO_STARTING_HP = 5000;
    public static final int HERO_STARTING_MANA = 80;
    public static final int HERO_STARTING_DEF = 2;
    public static final int HERO_STARTING_ENERGY = 100;
    public static final int HERO_MIN_STR = 8; // spec: 8-15 random
    public static final int HERO_MAX_STR = 15;
    public static final double HERO_SPEED = 180.0; // pixels per second

    /** Energy drained per second of continuous movement. */
    public static final double ENERGY_DRAIN_PER_SECOND = 0.5;

    /** 3x3 grid around hero for interactable objects (per spec). */
    public static final int INTERACTION_TILE_RANGE = 1;
    // NOTE: was 2; spec explicitly says "3x3 grid around hero" which means
    // 1-tile reach in any direction (Chebyshev distance 1). The previous
    // value of 2 let the player interact with things 2 tiles away.

    // =====================================================================
    // Inventory
    // =====================================================================
    public static final int INVENTORY_MAX_SIZE = 16; // 4 rows x 4 cols
    public static final int STORAGE_MAX_SIZE = 10;

    // =====================================================================
    // Hero Combat — Attack pacing, energy, unarmed
    // =====================================================================
    public static final int ATTACK_ENERGY_COST = 3;
    public static final int MAGIC_STAFF_MANA_COST = 15;
    // NOTE: was 5. Lowered so the player can sustain more swings before
    // needing food. Combined with energy drain on movement, 5 felt
    // punishingly restrictive.

    public static final int UNARMED_ATK = 1;
    public static final double UNARMED_COOLDOWN_SECONDS = 0.8;
    // NOTE: was 1.0. Slight speedup — unarmed feels too sluggish at 1.0,
    // and dropping it to 0.8 keeps it slower than sword (0.5) without
    // being unplayable.

    public static final double UNARMED_ARC_RADIUS = 1.0 * TILE_SIZE;

    // =====================================================================
    // Weapons
    // =====================================================================
    public static final int SWORD_ATK = 6;
    public static final double SWORD_COOLDOWN_SECONDS = 0.5;

    public static final int SWORD_FANCY_ATK = 5;
    public static final double SWORD_FANCY_COOLDOWN_SECONDS = 0.35;
    public static final double SWORD_FANCY_ARC_HALF_ANGLE_DEG = 70.0;

    public static final int SWORD_DARK_ATK = 9;
    public static final double SWORD_DARK_COOLDOWN_SECONDS = 0.75;

    public static final int AXE_ATK = 8;
    public static final double AXE_COOLDOWN_SECONDS = 0.7;
    public static final double AXE_ARC_RADIUS = 1.4 * TILE_SIZE;
    public static final double AXE_ARC_HALF_ANGLE_DEG = 65.0;

    public static final int HAMMER_ATK = 11;
    public static final double HAMMER_COOLDOWN_SECONDS = 1.1;
    public static final double HAMMER_ARC_RADIUS = 1.3 * TILE_SIZE;
    public static final double HAMMER_ARC_HALF_ANGLE_DEG = 75.0;

    public static final int STAFF_ATK = 4;
    public static final double STAFF_COOLDOWN_SECONDS = 0.4;
    public static final double STAFF_ARC_RADIUS = 2.0 * TILE_SIZE;
    public static final double STAFF_ARC_HALF_ANGLE_DEG = 40.0;

    public static final int DAGGER_ATK = 4;
    public static final double DAGGER_COOLDOWN_SECONDS = 0.25;
    public static final double DAGGER_THRUST_LENGTH = 1.5 * TILE_SIZE;
    public static final double DAGGER_THRUST_WIDTH = 0.5 * TILE_SIZE;

    public static final int SPEAR_ATK = 7;
    public static final double SPEAR_COOLDOWN_SECONDS = 0.6;
    public static final double SPEAR_THRUST_LENGTH = 2.5 * TILE_SIZE;
    public static final double SPEAR_THRUST_WIDTH = 0.6 * TILE_SIZE;

    public static final int MAGIC_STAFF_ATK = 8;
    public static final double MAGIC_STAFF_COOLDOWN_SECONDS = 1.2;
    public static final double MAGIC_STAFF_PROJECTILE_SPEED = 300.0;
    public static final double MAGIC_STAFF_MAX_RANGE = 12 * TILE_SIZE;

    public static final int BOW_ATK = 3;
    public static final double BOW_COOLDOWN_SECONDS = 0.9;

    public static final double BOW_PROJECTILE_SPEED = 520.0;
    public static final double BOW_MAX_RANGE = 8 * TILE_SIZE;

    // =====================================================================
    // Combat — Hitbox geometry (shared across attackers)
    // =====================================================================
    public static final double MELEE_ARC_RADIUS = 1.6 * TILE_SIZE;
    public static final double MELEE_ARC_HALF_ANGLE_DEG = 55.0;
    // NOTE: was 50°. Slight widening makes the arc more forgiving on
    // angles — clicking "near" an enemy hits more reliably.

    public static final double MELEE_HITBOX_LIFETIME_SECONDS = 0.18;
    // NOTE: was 0.15. Slightly longer so the swing animation reads better
    // visually and gives the player more "swing window" to land hits.

    public static final double PROJECTILE_HIT_RADIUS = 0.45 * TILE_SIZE;
    public static final double ATTACK_RANGE_BUFFER_PX = 4.0;

    // =====================================================================
    // Items — Stats and Effects
    // =====================================================================
    public static final int POTION_HEAL_AMOUNT = 16;
    // NOTE: was 5. With HERO_STARTING_HP = 50 and knight hits dealing
    // ~6-10 damage, healing 5 felt almost useless. 12 = a meaningful
    // "drink to survive" choice without trivializing combat.

    public static final int FOOD_ENERGY_AMOUNT = 35;
    // NOTE: was 5. Food restores energy; given ATTACK_ENERGY_COST = 3 and
    // walking drains energy continuously, 5 barely covered one attack.
    // 30 lets food meaningfully refresh you.

    public static final int ARMOR_DEF_BONUS = 4;
    public static final int RING_STR_BONUS = 3;
    public static final int RING_BLUE_DEF_BONUS = 3;

    public static final int MANA_POTION_RESTORE_AMOUNT = 30;
    public static final double SPEED_POTION_BONUS = 60.0;
    public static final double SPEED_POTION_DURATION_SECONDS = 8.0;

    // =====================================================================
    // Items — Scrolls
    // =====================================================================
    public static final double SHADOW_CLONE_LIFETIME_SECONDS = 7.0;
    // RENAMED from LIFETIME_SECONDS (was ambiguous — lifetime of what?).

    public static final int SHADOW_SCROLL_USE_COST = 15; // mana cost to read

    // =====================================================================
    // Enemies — Spawning
    // =====================================================================
    public static final int ENEMY_SPAWN_INTERVAL_SECONDS = 9; // per spec
    public static final int MAX_ENEMIES_ON_FLOOR = 5; // per spec

    /** Per-spawn probability of each enemy type. Should sum to 1.0. */
    public static final double KNIGHT_SPAWN_CHANCE = 0.60; // was 0 (broken — likely debug)
    public static final double SORCERER_SPAWN_CHANCE = 0.30; // was 1.0 (broken)
    public static final double NO_SPAWN_CHANCE = 0.10;
    // NOTE: previous values had Knight at 0% and Sorcerer at 100%, which
    // looked like leftover debug. Restored to spec values (60/30/10).

    // =====================================================================
    // Enemies — Knight
    // =====================================================================
    public static final int KNIGHT_STARTING_HP = 60;
    public static final int KNIGHT_DEF = 10; // armor reduces incoming by 1
    public static final int KNIGHT_BASE_ATK = 10; // spec: 4HP damage
    // Note: was duplicated as KNIGHT_DAMAGE elsewhere. Single name now.
    public static final int KNIGHT_VISION_RANGE = 5; // spec: 5 tiles
    public static final double KNIGHT_ATTACK_COOLDOWN_SECONDS = 1.2;
    // NOTE: was 3.0. The knight at 3s attacks once every three seconds,
    // which makes them feel passive (just a moving target). 1.5s gives
    // them rhythm — fast enough to feel threatening, slow enough to
    // dodge.

    public static final double KNIGHT_ARC_RADIUS = 1.4 * TILE_SIZE;

    public static final double ENEMY_SPEED = 130.0; // pixels per second
    public static final double DIAGONAL_FACTOR = 0.7071; // 1 / sqrt(2)

    // =====================================================================
    // Enemies — Sorcerer
    // =====================================================================
    public static final int SORCERER_STARTING_HP = 40;
    public static final int SORCERER_PROJECTILE_DAMAGE = 25;
    // NOTE: was 10. Spec says 8HP damage (page 8).
    public static final int SORCERER_PROJECTILE_COOLDOWN_SECONDS = 2; // spec
    public static final int SORCERER_TELEPORT_INTERVAL_SECONDS = 7; // spec
    public static final double SORCERER_TELEPORT_CHANCE = 0.50; // spec
    public static final int SORCERER_ATTACK_RANGE = 10; // tiles; design choice

    // =====================================================================
    // Containers
    // =====================================================================
    public static final int CONTAINER_FILL_THRESHOLD = 8; // roll 8+ on 1-10
    public static final int CONTAINER_FILL_MAX_ROLL = 10;

    // =====================================================================
    // Visual feedback (gameplay-affecting, not pure animation)
    // =====================================================================
    /** Camera shake duration when the hero takes damage. */
    public static final long HURT_SHAKE_DURATION_MS = 250;
    public static final int HURT_SHAKE_INTENSITY = 4;
    // Note: moved from GameScreen.SHAKE_* — these affect player feedback
    // strongly enough to warrant living in config.

    // =====================================================================
    // Persistence
    // =====================================================================
    public static final String DEFAULT_SAVE_FILE_NAME = "map_save.json";

    // =====================================================================
    // Random item types — used by GameObjectFactory for random map fills
    // =====================================================================
    public static final String[] ITEM_TYPES = {
            "potion", "food", "key", "gem", "sword", "bow",
            "armor", "ring", "scroll", "column", "sword_fancy", "sword_dark", "axe", "hammer", "staff", "dagger",
            "spear", "magic_staff", "potion_blue", "potion_green", "ring_blue", "searchable"
    };
}