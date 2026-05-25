package UI;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class SpriteRegistry {

    // Characters
    public static BufferedImage[] HERO;
    public static BufferedImage[] KNIGHT;
    public static BufferedImage[] SORCERER;

    // Items
    public static BufferedImage KEY;
    public static BufferedImage POTION;
    public static BufferedImage SCROLL;
    public static BufferedImage GEM;
    public static BufferedImage SWORD;
    public static BufferedImage BOW;

    // Objects
    public static BufferedImage CHEST;
    public static BufferedImage CRATE;

    public static void init() {
        BufferedImage characters = load("Graphics Asset Pack/characters x2.png");
        BufferedImage items      = load("Graphics Asset Pack/items x2.png");
        BufferedImage weapons    = load("Graphics Asset Pack/weapons x2.png");
        BufferedImage containers = load("Graphics Asset Pack/containers x2.png");

        if (characters != null) {
            HERO = new BufferedImage[4];
            KNIGHT = new BufferedImage[4];
            SORCERER = new BufferedImage[4];
            for (int i = 0; i < 4; i++) {
                KNIGHT[i]   = cropPixel(characters, i * 32, 88,  32, 40);
                HERO[i]     = cropPixel(characters, i * 32, 152, 32, 40);
                SORCERER[i] = cropPixel(characters, i * 32, 216, 32, 40);
                }
            
        }

        if (items != null) {
            KEY    = crop(items, 0, 0, 32, 32);
            POTION = crop(items, 0, 1, 32, 32);
            GEM    = crop(items, 3, 1, 32, 32);
            SCROLL = crop(items, 0, 3, 32, 32);
        }

        if (weapons != null) {
            SWORD = crop(weapons, 0, 0, 32, 32);
            BOW   = crop(weapons, 0, 4, 32, 32);
        }

        if (containers != null) {
            CHEST = crop(containers, 0, 0, 32, 32);
            CRATE = crop(containers, 1, 0, 32, 32);
        }
    }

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
    // Cuts a single sprite out of a sheet by grid position (col, row)
    private static BufferedImage crop(BufferedImage sheet, int col, int row, int w, int h) {
        return sheet.getSubimage(col * w, row * h, w, h);
    }

    // Cuts a sprite using raw pixel coordinates
    private static BufferedImage cropPixel(BufferedImage sheet, int x, int y, int w, int h) {
        return sheet.getSubimage(x, y, w, h);
    }
}
