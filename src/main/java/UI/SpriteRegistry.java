package UI;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Central registry for all game sprites.
 * Call SpriteRegistry.init() once at startup (GameScreen constructor).
 *
 * Sheet layout (all x2 = 32px tiles):
 * characters x2.png — 4-frame walk cycle rows: knight=row3(y88),
 * hero=row5(y152), sorcerer=row7(y216)
 * items x2.png — 6 cols × 4 rows: keys(r0), potions+rings(r1), coins(r2),
 * scrolls(r3)
 * weapons x2.png — 10 cols × 10 rows: various swords, axes, staves, bow
 * containers x2.png — 4 cols × 6 rows: chests closed/open, crate, food bag,
 * potion bag
 * walls x2.png — 30 cols × 8 rows: stone walls, floor tile, candle
 */
public class SpriteRegistry {

    // ── Characters (4-frame walk animation) ──────────────────────────────────
    public static BufferedImage[] HERO;
    public static BufferedImage[] KNIGHT;
    public static BufferedImage[] SORCERER;

    // ── Items ─────────────────────────────────────────────────────────────────
    public static BufferedImage KEY; // items [0,0] — iron key
    public static BufferedImage KEY_GOLD; // items [2,0] — gold key
    public static BufferedImage POTION_RED; // items [0,1] — health potion
    public static BufferedImage POTION_BLUE; // items [1,1] — mana potion
    public static BufferedImage POTION_GREEN; // items [2,1] — energy potion
    public static BufferedImage RING; // items [3,1] — ring
    public static BufferedImage RING_BLUE; // items [4,1] — ring (blue gem)
    public static BufferedImage GEM; // items [5,1] — gem
    public static BufferedImage SCROLL; // items [1,3] — book/scroll (red book)
    public static BufferedImage SCROLL_ALT; // items [2,3] — rune scroll

    // ── Weapons ───────────────────────────────────────────────────────────────
    public static BufferedImage SWORD; // weapons [1,1] — classic sword
    public static BufferedImage SWORD_FANCY; // weapons [4,1] — fancy gold sword
    public static BufferedImage SWORD_DARK; // weapons [4,3] — dark sword
    public static BufferedImage AXE; // weapons [3,2] — axe
    public static BufferedImage BOW; // weapons [5,9] — bow
    public static BufferedImage STAFF; // weapons [1,5] — wooden staff
    public static BufferedImage DAGGER; // weapons [4,4] — dagger
    public static BufferedImage SPEAR; // weapons [0,7] — spear
    public static BufferedImage HAMMER; // weapons [2,4] — hammer / mace
    public static BufferedImage SHIELD; // weapons [8,1] — shield
    public static BufferedImage CROSSBOW; // weapons [9,7] — crossbow
    public static BufferedImage MAGIC_STAFF; // weapons [5,5] — magic staff (sorcerer)

    // ── Containers & Objects ──────────────────────────────────────────────────
    public static BufferedImage CHEST_CLOSED; // containers [0,0] — chest closed
    public static BufferedImage CHEST_OPEN; // containers [0,2] — chest open (loot visible)
    public static BufferedImage CRATE; // containers [2,0] — wooden crate
    public static BufferedImage FOOD_BAG; // containers [3,4] — food/meat bag
    public static BufferedImage POTION_BAG; // containers [3,5] — potion bag

    // ── Tiles ─────────────────────────────────────────────────────────────────
    public static BufferedImage FLOOR_STONE; // walls [0,4] — dark stone floor tile
    public static BufferedImage WALL_STONE; // walls [0,1] — brick wall tile
    public static BufferedImage CANDLE; // walls [1,6] — lit candle (static alias)

    /** 8-frame candle flame animation (cols 1-8, row 6 of walls sheet). */
    public static BufferedImage[] CANDLE_FRAMES;

    /** 8-frame candle base/body animation (cols 1-8, row 7 of walls sheet). */
    public static BufferedImage[] CANDLE_BASE_FRAMES;

    /** Arrow — a thin 8x32 crop from the SPEAR sprite, used for bow projectiles. */
    public static BufferedImage ARROW;

    // Keep old alias so nothing else breaks
    public static BufferedImage CHEST;
    public static BufferedImage POTION;
    public static BufferedImage BAG;
    public static BufferedImage ARMOR;
    // ─────────────────────────────────────────────────────────────────────────

    public static void init() {
        BufferedImage characters = load("Graphics Asset Pack/characters x2.png");
        BufferedImage items = load("Graphics Asset Pack/items x2.png");
        BufferedImage weapons = load("Graphics Asset Pack/weapons x2.png");
        BufferedImage containers = load("Graphics Asset Pack/containers x2.png");
        BufferedImage walls = load("Graphics Asset Pack/walls and statics x2.png");
        // BufferedImage bagSheet = load("Graphics Asset Pack/bag - empty.png"); //
        // image removed — re-enable when asset is back
        // Characters — each row has 4 walk frames at 32×32; heads extend 8px into row
        // above
        if (characters != null) {
            HERO = new BufferedImage[4];
            KNIGHT = new BufferedImage[4];
            SORCERER = new BufferedImage[4];
            for (int i = 0; i < 4; i++) {
                KNIGHT[i] = cropPixel(characters, i * 32, 88, 32, 40);
                HERO[i] = cropPixel(characters, i * 32, 152, 32, 40);
                SORCERER[i] = cropPixel(characters, i * 32, 216, 32, 40);
            }
            ARMOR = cropPixel(characters,64,20,32,40); // knight armor (for hero when knight is equipped)
        }
        // if (bagSheet != null) {
        // BAG = bagSheet; // use the whole image — it's already one sprite
        // }

        // Items sheet — 32×32 grid
        if (items != null) {
            KEY = crop(items, 0, 0);
            KEY_GOLD = crop(items, 2, 0);
            POTION_RED = crop(items, 0, 1);
            POTION_BLUE = crop(items, 1, 1);
            POTION_GREEN = crop(items, 2, 1);
            RING = crop(items, 3, 1);
            RING_BLUE = crop(items, 4, 1);
            GEM = crop(items, 5, 1);
            SCROLL = crop(items, 5, 3);
            SCROLL_ALT = crop(items, 2, 3);

            // Legacy aliases
            POTION = POTION_RED;
        }

        // Weapons sheet — 32×32 grid
        if (weapons != null) {
            SWORD = crop(weapons, 1, 1);
            SWORD_FANCY = crop(weapons, 4, 1);
            SWORD_DARK = crop(weapons, 4, 3);
            AXE = crop(weapons, 3, 2);
            BOW = cropPixel(weapons, 6 * 32, 8 * 32, 32, 64); // bow: col 5, row 9
            STAFF = crop(weapons, 1, 5);
            DAGGER = crop(weapons, 4, 4);
            SPEAR = crop(weapons, 0, 7);
            HAMMER = crop(weapons, 2, 4);
            SHIELD = crop(weapons, 8, 1);
            CROSSBOW = crop(weapons, 9, 7);
            MAGIC_STAFF = crop(weapons, 5, 5);
        }

        // Containers sheet — 32×32 grid
        if (containers != null) {
            CHEST_CLOSED = crop(containers, 0, 0);
            CHEST_OPEN = crop(containers, 0, 2);
            CRATE = crop(containers, 2, 0);
            FOOD_BAG = crop(containers, 3, 4);
            POTION_BAG = crop(containers, 3, 5);

            // Legacy alias
            CHEST = CHEST_CLOSED;
        }

        // Walls sheet — 32×32 grid
        if (walls != null) {
            WALL_STONE = crop(walls, 0, 1);
            FLOOR_STONE = crop(walls, 0, 4);
            CANDLE = cropPixel(walls, 1 * 32, 6 * 32, 32, 32); // single static frame (col 1, row 6)

            // Candle flame animation — cols 1-8, row 6 (8 frames)
            CANDLE_FRAMES = new BufferedImage[8];
            for (int i = 0; i < 8; i++) {
                CANDLE_FRAMES[i] = crop(walls, i + 1, 6);
            }

            // Candle base/body animation — cols 1-8, row 7 (8 frames)
            CANDLE_BASE_FRAMES = new BufferedImage[8];
            for (int i = 0; i < 8; i++) {
                CANDLE_BASE_FRAMES[i] = crop(walls, i + 1, 7);
            }
        }

        if (weapons != null) {
            ARROW = cropPixel(weapons, 5 * 32, 8 * 32, 32, 64);
        }
    }

    public static BufferedImage weaponSprite(String type) {
        switch (type) {
            case "sword":
                return SWORD;
            case "bow":
                return BOW;
            // add other weapons as you introduce them
            default:
                return SWORD;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static BufferedImage load(String path) {
        try {
            InputStream is = SpriteRegistry.class.getClassLoader().getResourceAsStream(path);
            if (is == null) {
                System.err.println("Sprite not found: " + path);
                return null;
            }
            return ImageIO.read(is);
        } catch (IOException e) {
            System.err.println("Failed to load sprite: " + e.getMessage());
            return null;
        }
    }

    /** Cuts a 32×32 sprite from a sheet by grid column/row. */
    private static BufferedImage crop(BufferedImage sheet, int col, int row) {
        return sheet.getSubimage(col * 32, row * 32, 32, 32);
    }

    /** Cuts a sprite using raw pixel coordinates and explicit size. */
    public static BufferedImage cropPixel(BufferedImage sheet, int x, int y, int w, int h) {
        return sheet.getSubimage(x, y, w, h);
    }

}
