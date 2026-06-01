package UI.registeries;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Central registry for game sprites.
 *
 * Lifecycle:
 * 1. Sprites are loaded and cropped once at startup via init().
 * 2. After init(), every public static field is either a valid image
 * or null (if the source sheet was missing). Renderers should
 * always null-check or rely on the lookup methods which return
 * null gracefully.
 *
 * Two ways to access sprites:
 * - Direct field access (e.g. SpriteRegistry.SWORD) — use when the
 * caller knows exactly which sprite it wants.
 * - Lookup methods (spriteFor, characterFrames, weaponSprite,
 * colorFor) — use when the sprite is chosen by a type string at
 * runtime. THESE ARE THE EXTENSION POINTS: to add support for a
 * new type, add a case to the relevant method here.
 *
 * Sheet layout (all "x2" sheets — 32px tiles):
 * characters x2.png — walk cycles: knight row 3 (y=88),
 * hero row 5 (y=152), sorcerer row 7 (y=216).
 * Heads extend 8px above (40px tall total).
 * items x2.png — 6 cols × 4 rows.
 * weapons x2.png — 10 cols × 10 rows.
 * containers x2.png — 4 cols × 6 rows.
 * walls x2.png — 30 cols × 8 rows.
 */
public class SpriteRegistry {

    // ───────────────────────────────────────────────────────────────────────
    // Constants
    // ───────────────────────────────────────────────────────────────────────

    private static final int TILE = 32;
    private static final int CHARACTER_HEIGHT = 40; // walk-cycle frames are 32x40

    // ───────────────────────────────────────────────────────────────────────
    // Sprite fields (populated by init)
    // ───────────────────────────────────────────────────────────────────────

    // Characters — 4-frame walk cycles
    public static BufferedImage[] HERO;
    public static BufferedImage[] KNIGHT;
    public static BufferedImage[] SORCERER;

    // Items
    public static BufferedImage KEY;
    public static BufferedImage KEY_GOLD;
    public static BufferedImage POTION_RED;
    public static BufferedImage POTION_BLUE;
    public static BufferedImage POTION_GREEN;
    public static BufferedImage RING;
    public static BufferedImage RING_BLUE;
    public static BufferedImage GEM;
    public static BufferedImage SCROLL;
    public static BufferedImage SCROLL_ALT;
    public static BufferedImage FINISH_SCROLL;

    // Weapons
    public static BufferedImage SWORD;
    public static BufferedImage SWORD_FANCY;
    public static BufferedImage SWORD_DARK;
    public static BufferedImage AXE;
    public static BufferedImage BOW;
    public static BufferedImage STAFF;
    public static BufferedImage DAGGER;
    public static BufferedImage SPEAR;
    public static BufferedImage HAMMER;
    public static BufferedImage MAGIC_STAFF;
    public static BufferedImage ARROW;

    // Containers
    public static BufferedImage CHEST_CLOSED;
    public static BufferedImage CHEST_OPEN;
    public static BufferedImage CRATE;
    public static BufferedImage FOOD_BAG;
    public static BufferedImage POTION_BAG;

    // Tiles and static decor
    public static BufferedImage FLOOR_STONE;
    public static BufferedImage WALL_STONE;
    public static BufferedImage SEARCHABLE_LOCATION;
    public static BufferedImage CANDLE_STATIC;
    public static BufferedImage COLUMN;

    // Equipment that uses a non-weapon sprite (knight armor on hero, etc.)
    public static BufferedImage ARMOR;

    // Animated decor frames (rendered by walking the array, not via spriteFor)
    public static BufferedImage[] CANDLE_FRAMES;
    public static BufferedImage[] CANDLE_BASE_FRAMES;

    // ───────────────────────────────────────────────────────────────────────
    // Initialization
    // ───────────────────────────────────────────────────────────────────────

    public static void init() {
        BufferedImage characters = load("Graphics Asset Pack/characters x2.png");
        BufferedImage items = load("Graphics Asset Pack/items x2.png");
        BufferedImage weapons = load("Graphics Asset Pack/weapons x2.png");
        BufferedImage containers = load("Graphics Asset Pack/containers x2.png");
        BufferedImage walls = load("Graphics Asset Pack/walls and statics x2.png");

        loadCharacters(characters);
        loadItems(items);
        loadWeapons(weapons);
        loadContainers(containers);
        loadWalls(walls);
    }

    private static void loadCharacters(BufferedImage sheet) {
        if (sheet == null)
            return;
        HERO = new BufferedImage[4];
        KNIGHT = new BufferedImage[4];
        SORCERER = new BufferedImage[4];
        for (int i = 0; i < 4; i++) {
            KNIGHT[i] = sheet.getSubimage(i * TILE, 88, TILE, CHARACTER_HEIGHT);
            HERO[i] = sheet.getSubimage(i * TILE, 152, TILE, CHARACTER_HEIGHT);
            SORCERER[i] = sheet.getSubimage(i * TILE, 216, TILE, CHARACTER_HEIGHT);
        }
        ARMOR = sheet.getSubimage(64, 20, TILE, CHARACTER_HEIGHT);
    }

    private static void loadItems(BufferedImage sheet) {
        if (sheet == null)
            return;
        KEY = sheet.getSubimage(0 * TILE, 0 * TILE, TILE, TILE);
        KEY_GOLD = sheet.getSubimage(2 * TILE, 0 * TILE, TILE, TILE);
        POTION_RED = sheet.getSubimage(0 * TILE, 1 * TILE, TILE, TILE);
        POTION_BLUE = sheet.getSubimage(1 * TILE, 1 * TILE, TILE, TILE);
        POTION_GREEN = sheet.getSubimage(2 * TILE, 1 * TILE, TILE, TILE);
        RING = sheet.getSubimage(3 * TILE, 1 * TILE, TILE, TILE);
        RING_BLUE = sheet.getSubimage(4 * TILE, 1 * TILE, TILE, TILE);
        GEM = sheet.getSubimage(5 * TILE, 1 * TILE, TILE, TILE);
        SCROLL = sheet.getSubimage(5 * TILE, 3 * TILE, TILE, TILE);
        SCROLL_ALT = sheet.getSubimage(2 * TILE, 3 * TILE, TILE, TILE);
        FINISH_SCROLL = sheet.getSubimage(2 * TILE, 3 * TILE, TILE, TILE);
    }

    private static void loadWeapons(BufferedImage sheet) {
        if (sheet == null)
            return;
        SWORD = sheet.getSubimage(56, 21, 46, 46);
        SWORD_FANCY = sheet.getSubimage(0, 272, 34, 42);
        SWORD_DARK = sheet.getSubimage(122, 19, 43, 43);
        AXE = sheet.getSubimage(92, 147, 43, 43);
        BOW = sheet.getSubimage(189, 265, 36, 47);
        DAGGER = sheet.getSubimage(0, 0, 33, 33);
        SPEAR = sheet.getSubimage(119, 256, 49, 60);
        HAMMER = sheet.getSubimage(27, 76, 42, 48);
        MAGIC_STAFF = sheet.getSubimage(88, 255, 49, 61);
        STAFF = sheet.getSubimage(56, 255, 49, 61);
        ARROW = sheet.getSubimage(155, 277, 41, 42);
    }

    private static void loadContainers(BufferedImage sheet) {
        if (sheet == null)
            return;
        CHEST_CLOSED = sheet.getSubimage(0 * TILE, 0 * TILE, TILE, TILE);
        CHEST_OPEN = sheet.getSubimage(0 * TILE, 2 * TILE, TILE, TILE);
        CRATE = sheet.getSubimage(64, 21, 31, 41);
        FOOD_BAG = sheet.getSubimage(3 * TILE, 4 * TILE, TILE, TILE);
        POTION_BAG = sheet.getSubimage(3 * TILE, 5 * TILE, TILE, TILE);
    }

    private static void loadWalls(BufferedImage sheet) {
        if (sheet == null)
            return;
        WALL_STONE = sheet.getSubimage(0 * TILE, 1 * TILE, TILE, TILE);
        FLOOR_STONE = sheet.getSubimage(0 * TILE, 4 * TILE, TILE, TILE);

        CANDLE_FRAMES = new BufferedImage[8];
        CANDLE_BASE_FRAMES = new BufferedImage[8];
        for (int i = 0; i < 8; i++) {
            CANDLE_FRAMES[i] = sheet.getSubimage((i + 1) * TILE, 6 * TILE, TILE, TILE);
            CANDLE_BASE_FRAMES[i] = sheet.getSubimage((i + 1) * TILE, 7 * TILE, TILE, TILE);
        }
        CANDLE_STATIC = sheet.getSubimage(253, 216, 35, 35);
        COLUMN = sheet.getSubimage(383, 168, 37, 63);
        SEARCHABLE_LOCATION = sheet.getSubimage(672, 159, 32, 32);
    }

    // ───────────────────────────────────────────────────────────────────────
    // Lookups — the public extension API
    // ───────────────────────────────────────────────────────────────────────

    /**
     * Returns the sprite for any object type that has a static (non-animated)
     * representation, regardless of whether the factory currently creates it.
     *
     * Returns null if the type is unknown, AND for types whose rendering
     * depends on runtime state (candle = animated; chest = open/closed).
     * Renderers must handle those cases before falling through to this
     * lookup.
     *
     * Extend this method when introducing a new type with a sprite. No
     * renderer changes needed — both GameRenderer and DesignScreen route
     * through here.
     */
    public static BufferedImage spriteFor(String type) {
        if (type == null)
            return null;
        switch (type) {
            // Items
            case "key":
                return KEY;
            case "key_gold":
                return KEY_GOLD;
            case "potion":
                return POTION_RED;
            case "potion_red":
                return POTION_RED;
            case "potion_blue":
                return POTION_BLUE;
            case "potion_green":
                return POTION_GREEN;
            case "ring":
                return RING;
            case "ring_blue":
                return RING_BLUE;
            case "gem":
                return GEM;
            case "scroll":
                return SCROLL;
            case "scroll_alt":
                return SCROLL_ALT;
            case "food":
                return FOOD_BAG;
            // Weapons
            case "sword":
                return SWORD;
            case "sword_fancy":
                return SWORD_FANCY;
            case "sword_dark":
                return SWORD_DARK;
            case "axe":
                return AXE;
            case "bow":
                return BOW;

            case "staff":
                return STAFF;
            case "magic_staff":
                return MAGIC_STAFF;
            case "dagger":
                return DAGGER;
            case "spear":
                return SPEAR;
            case "hammer":
                return HAMMER;
            // Containers & static decor
            case "crate":
                return CRATE;
            case "potion_bag":
                return POTION_BAG;
            // Equipment
            case "armor":
                return ARMOR;
            // Static map elements
            case "wall":
                return WALL_STONE;
            case "column":
                return COLUMN; // reuse wall until dedicated
            case "floor":
                return FLOOR_STONE;
            // State-dependent — renderer special-cases these
            case "candle":
                return CANDLE_STATIC;
            case "chest":
                return CHEST_CLOSED;
            case "searchable":
                return SEARCHABLE_LOCATION;
            case "finish_scroll":
                return FINISH_SCROLL;
            default:
                return null;
        }
    }

    /**
     * Returns the 4-frame walk-cycle array for a character type. Used by
     * the renderer for hero, enemies, and shadow clones.
     *
     * Falls back to KNIGHT frames for unknown types so the game keeps
     * rendering rather than crashing. Add new character types here.
     */
    public static BufferedImage[] characterFrames(String type) {
        if (type == null)
            return KNIGHT;
        switch (type) {
            case "hero":
                return HERO;
            case "knight":
                return KNIGHT;
            case "sorcerer":
                return SORCERER;
            default:
                return KNIGHT;
        }
    }

    /**
     * Returns the weapon sprite an NPC of the given type carries. This is
     * separate from spriteFor because NPCs don't have inventories — they
     * just visually hold a weapon. To give a new enemy type a different
     * visible weapon, add a case here.
     *
     * Returns null if the enemy type holds no visible weapon (e.g.
     * sorcerers cast spells with a staff but we render their attacks as
     * projectiles, not a held sprite).
     */
    public static BufferedImage enemyWeaponSprite(String type) {
        if (type == null)
            return null;
        switch (type) {
            case "knight":
                return SWORD_DARK;
            case "sorcerer":
                return null; // sorcerers don't display a held weapon
            default:
                return SWORD_DARK; // future enemies default to dark sword
        }
    }

    /**
     * Fallback color used when no sprite is available for a type. The
     * renderer paints a small colored block when the sprite lookup
     * returns null and the type has no specialized rendering path.
     */
    public static java.awt.Color colorFor(String type) {
        if (type == null)
            return new java.awt.Color(140, 140, 160);
        switch (type) {
            case "potion":
            case "potion_red":
                return new java.awt.Color(200, 50, 50);
            case "potion_blue":
                return new java.awt.Color(50, 80, 200);
            case "potion_green":
                return new java.awt.Color(50, 180, 80);
            case "scroll":
            case "scroll_alt":
                return new java.awt.Color(140, 80, 200);
            case "key":
            case "key_gold":
                return new java.awt.Color(220, 200, 60);
            case "gem":
                return new java.awt.Color(60, 200, 200);
            case "ring":
            case "ring_blue":
                return new java.awt.Color(200, 160, 60);
            case "food":
                return new java.awt.Color(180, 120, 60);
            case "sword":
            case "sword_fancy":
            case "sword_dark":
            case "dagger":
                return new java.awt.Color(180, 180, 220);
            case "bow":
            case "crossbow":
                return new java.awt.Color(180, 130, 60);
            case "staff":
            case "magic_staff":
                return new java.awt.Color(140, 100, 60);
            case "axe":
            case "hammer":
                return new java.awt.Color(150, 80, 60);
            case "spear":
                return new java.awt.Color(170, 170, 190);
            case "shield":
                return new java.awt.Color(120, 110, 90);
            case "armor":
                return new java.awt.Color(100, 150, 200);
            case "crate":
                return new java.awt.Color(140, 100, 60);
            case "potion_bag":
                return new java.awt.Color(120, 80, 130);
            case "chest":
                return new java.awt.Color(180, 130, 50);
            case "wall":
                return new java.awt.Color(60, 60, 60);
            case "column":
                return new java.awt.Color(80, 80, 80);
            case "floor":
                return new java.awt.Color(110, 100, 90);
            case "candle":
                return new java.awt.Color(255, 200, 60);
            case "searchable":
                return new java.awt.Color(70, 90, 110);
            default:
                return new java.awt.Color(140, 140, 160);
        }
    }

    // ───────────────────────────────────────────────────────────────────────
    // Cropping helpers
    // ───────────────────────────────────────────────────────────────────────

    private static BufferedImage load(String path) {
        try {
            InputStream is = SpriteRegistry.class.getClassLoader().getResourceAsStream(path);
            if (is == null) {
                System.err.println("Sprite not found: " + path);
                return null;
            }
            return ImageIO.read(is);
        } catch (IOException e) {
            System.err.println("Failed to load sprite " + path + ": " + e.getMessage());
            return null;
        }
    }

    private SpriteRegistry() {
    }
}