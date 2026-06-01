package domain.world;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;
import domain.character.Character;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Obstacle;
import domain.gameobjects.SearchableLocation;
import domain.gameobjects.Storage;

public class Map {

    private int width;
    private int height;
    private GameObject[][] grid; // items, chests, storage on the grid

    public Map() {
        this.width = GameConfig.MAP_DEFAULT_WIDTH;
        this.height = GameConfig.MAP_DEFAULT_HEIGHT;
        this.initializeEmptyMap();
    }

    public Map(int width, int height) {
        this.width = width;
        this.height = height;
        this.initializeEmptyMap();
    }

    public void initializeEmptyMap() {
        grid = new GameObject[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = null;
            }
        }
    }

    // From Diagram 1 (Design Map): places a created object on its (x, y) tile
    public void addObject(GameObject createdObject) {
        int x = createdObject.getTileX();
        int y = createdObject.getTileY();

        if (isWithinBounds(x, y)) {
            grid[x][y] = createdObject;
        }
    }

    // From Diagram 7 (Display): returns the type of object at given coordinates
    public String getType(int x, int y) {
        if (!isWithinBounds(x, y)) {
            return null;
        }
        GameObject obj = grid[x][y];
        if (obj == null) {
            return null;
        }
        return obj.getType();
    }

    // Helper: returns the GameObject at (x, y), or null if tile is empty or out of
    // bounds
    // Used by PlayManager for Diagrams 7, 8, 9 to retrieve the actual object after
    // getting its type
    public GameObject getObject(int x, int y) {
        if (!isWithinBounds(x, y)) {
            return null;
        }
        GameObject obj = grid[x][y];
        if (obj == null) {
            return null;
        }
        return obj;
    }

    // Helper: removes the object from the tile at (x, y)
    // Used after taking an item from the ground (Diagram 8)
    public void removeObject(int x, int y) {
        if (isWithinBounds(x, y)) {
            grid[x][y] = null;
        }
    }

    // From Diagram 3 (Load Map): places each object from the list onto its tile on
    // the grid
    public void placeItems(List<GameObject> itemlist) {
        for (GameObject item : itemlist) {
            int x = item.getTileX();
            int y = item.getTileY();
            if (isWithinBounds(x, y)) {
                grid[x][y] = item;
            }
        }
    }

    public void placeCharacter(List<Character> characters) {
        List<int[]> emptyTiles = getEmptyTiles();
        java.util.Random random = new java.util.Random();

        for (Character character : characters) {
            if (emptyTiles.isEmpty()) {
                break;
            }
            int index = random.nextInt(emptyTiles.size());
            int[] chosenTile = emptyTiles.remove(index);
            character.placeAtTile(chosenTile[0], chosenTile[1]);
        }
    }

    // Helper: checks if coordinates are within map boundaries
    public boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    // Helper: returns the tile at (x, y), or null if out of bounds

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public GameObject[][] getGrid() {
        return grid;
    }

    /**
     * Returns a list of all empty tile coordinates in the map.
     *
     * REQUIRES:
     * - Map must be initialized (grid is non-null).
     * - width > 0 and height > 0.
     *
     * MODIFIES:
     * - Nothing. The map state is not modified.
     *
     * EFFECTS:
     * - Returns a List<int[]> containing all (x, y) coordinates where grid[x][y] ==
     * null.
     * - Coordinates are returned in order: x increases first (inner loop),
     * then y increases (outer loop), starting from (0, 0) to (width-1, height-1).
     * - If no empty tiles exist, returns an empty list (not null).
     * - Each element is a 2-element int array [x, y] representing a tile
     * coordinate.
     */
    public List<int[]> getEmptyTiles() {
        List<int[]> emptyTiles = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y] == null) {
                    emptyTiles.add(new int[] { x, y });
                }
            }
        }
        return emptyTiles;
    }

    /**
     * REQUIRES: x and y are integer tilecoordinates (any value accepted;
     * out-of-bounds is handled).
     *
     * MODIFIES: nothing
     *
     * EFFECTS: Returns false if (x, y) is outside [0, width) x [0, height).
     * Returns false if grid[x][y] is an Obstacle.
     * Returns false if grid[x][y] is a Chest.
     * Returns true if the tile is in-bounds and contains anything
     * else (another item, or null/empty).
     */
    public boolean isWalkable(int x, int y) {
        if (!isWithinBounds(x, y))
            return false;
        if (grid[x][y] instanceof Obstacle)
            return false;
        if (grid[x][y] instanceof Chest)
            return false;
        if (grid[x][y] instanceof Storage)
            return false;
        if (grid[x][y] instanceof SearchableLocation)
            return false;
        return true;
    }

    // NEW: convert pixel coordinate to tile coordinate
    public static int pixelToTile(double pixel) {
        return (int) (pixel / GameConfig.TILE_SIZE);
    }

    // NEW: get the center pixel position of a tile
    public static double tileToPixelCenter(int tile) {
        return tile * GameConfig.TILE_SIZE + GameConfig.TILE_SIZE / 2.0;
    }

    // NEW: get the top-left pixel position of a tile
    public static int tileToPixel(int tile) {
        return tile * GameConfig.TILE_SIZE;
    }
}
