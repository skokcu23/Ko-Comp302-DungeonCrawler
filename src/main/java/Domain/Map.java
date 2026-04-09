package Domain;

import java.util.ArrayList;
import java.util.List;

import Technical.GameConfig;

public class Map {

    private int width;
    private int height;
    private Tile[][] grid;

    public Map() {
        this.width = GameConfig.MAP_DEFAULT_WIDTH;
        this.height = GameConfig.MAP_DEFAULT_HEIGHT;
    }

    public Map(int width, int height) {
        this.width = width;
        this.height = height;
    }

    // From Diagram 1 (Design Map): fills the entire grid with empty Tile objects
    public void initializeEmptyMap() {
        grid = new Tile[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = new Tile(x, y);
            }
        }
    }

    // From Diagram 1 (Design Map): places a created object on its (x, y) tile
    public void addObject(GameObject createdObject) {
        int x = createdObject.getX();
        int y = createdObject.getY();

        if (isWithinBounds(x, y)) {
            grid[x][y].setOccupant(createdObject);
        }
    }

    // From Diagram 4 (Randomly Place Items): returns all tiles that have no
    // occupant
    public List<Tile> getEmptyTiles() {
        List<Tile> emptyTiles = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y].isEmpty()) {
                    emptyTiles.add(grid[x][y]);
                }
            }
        }
        return emptyTiles;
    }

    // From Diagram 6 (Move Hero): changes position of a character on the map
    // Validates the target position is within bounds and not occupied by a blocking
    // object
    // Then updates the character's coordinates
    public void changePosition(Character character, int x, int y) {
        if (!isWithinBounds(x, y)) {
            return;
        }

        Tile targetTile = grid[x][y];

        // Check if the tile is occupied by a large/blocking object (wall, column,
        // crate, chest)
        if (!targetTile.isEmpty()) {
            GameObject occupant = targetTile.getOccupant();
            String type = occupant.getType();
            // Static objects block movement
            if (occupant instanceof Obstacle || occupant instanceof Chest || occupant instanceof Storage) {
                return;
            }
            // Items on the ground do NOT block movement (hero can stand on same tile)
        }

        character.setX(x);
        character.setY(y);
    }

    // From Diagram 7 (Display): returns the type of object at given coordinates
    public String getType(int x, int y) {
        if (!isWithinBounds(x, y)) {
            return null;
        }
        Tile tile = grid[x][y];
        if (tile.isEmpty()) {
            return null;
        }
        return tile.getOccupant().getType();
    }

    // Helper: returns the GameObject at (x, y), or null if tile is empty or out of
    // bounds
    // Used by PlayManager for Diagrams 7, 8, 9 to retrieve the actual object after
    // getting its type
    public GameObject getObject(int x, int y) {
        if (!isWithinBounds(x, y)) {
            return null;
        }
        Tile tile = grid[x][y];
        if (tile.isEmpty()) {
            return null;
        }
        return tile.getOccupant();
    }

    // Helper: removes the object from the tile at (x, y)
    // Used after taking an item from the ground (Diagram 8)
    public void removeObject(int x, int y) {
        if (isWithinBounds(x, y)) {
            grid[x][y].setOccupant(null);
        }
    }

    // From Diagram 3 (Load Map): places each object from the list onto its tile on
    // the grid
    public void placeItems(List<GameObject> itemlist) {
        for (GameObject item : itemlist) {
            int x = item.getX();
            int y = item.getY();
            if (isWithinBounds(x, y)) {
                grid[x][y].setOccupant(item);
            }
        }
    }

    // From Diagram 5 (Start GamePlay): places characters at random empty tiles on
    // the map
    public List<Character> placeCharacter(List<Character> characters) {
        List<Tile> emptyTiles = getEmptyTiles();
        java.util.Random random = new java.util.Random();

        for (Character character : characters) {
            if (emptyTiles.isEmpty()) {
                break;
            }
            int index = random.nextInt(emptyTiles.size());
            Tile chosenTile = emptyTiles.remove(index);
            character.setX(chosenTile.getX());
            character.setY(chosenTile.getY());
        }

        return characters;
    }

    // Helper: checks if coordinates are within map boundaries
    private boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    // Helper: returns the tile at (x, y), or null if out of bounds
    public Tile getTile(int x, int y) {
        if (isWithinBounds(x, y)) {
            return grid[x][y];
        }
        return null;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Tile[][] getGrid() {
        return grid;
    }
}
