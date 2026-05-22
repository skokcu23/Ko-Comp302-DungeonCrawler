package domain.world;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import domain.gameobjects.Chest;
import domain.gameobjects.GenericItem;
import domain.gameobjects.Obstacle;
import domain.gameobjects.Item;
/** * 
 *   1. In-bounds, empty tile              → true
 *   2. x < 0 (out of bounds)             → false
 *   3. x >= width (out of bounds)        → false
 *   4. y < 0 (out of bounds)             → false
 *   5. y >= height (out of bounds)       → false
 *   6. Tile holds Obstacle               → false
 *   7. Tile holds Chest                  → false
 *   8. Tile holds a non-blocking item    → true
  */
public class MapIsWalkableTest {
private Map map;
@BeforeEach
    public void setUp() {
        // Use a small 5x5 map so coordinates are easy to reason about
        map = new Map(5, 5);
    }
//Test case 1: In-bounds, empty tile should be walkable
@Test
    public void testIsWalkable() {
        assertTrue(map.isWalkable(2, 2), "In-bounds, empty tile should be walkable");
    }
//Test case 2: x < 0 (out of bounds) should not be walkable
@Test
    public void testIsWalkable_OutOfBoundsNegativeX() {
        assertFalse(map.isWalkable(-1, 2), "x < 0 should not be walkable");
    }
//Test case 3: x >= width (out of bounds) should not be walkable
@Test
    public void testIsWalkable_OutOfBoundsXTooLarge() {
        assertFalse(map.isWalkable(6, 2), "x >= width should not be walkable");
    }
//Test case 4: y < 0 (out of bounds) should not be walkable
@Test
    public void testIsWalkable_OutOfBoundsNegativeY() {
        assertFalse(map.isWalkable(2, -1), "y < 0 should not be walkable");
    }
//Test case 5: y >= height (out of bounds) should not be walkable
@Test
    public void testIsWalkable_OutOfBoundsYTooLarge() {
        assertFalse(map.isWalkable(2, 6), "y >= height should not be walkable");
    }
//Test case 6: Tile holds Obstacle should not be walkable
@Test
    public void testIsWalkable_Obstacle() {
        map.getGrid()[1][1] = new Obstacle("rock");
        assertFalse(map.isWalkable(1, 1), "Tile with Obstacle should not be walkable");
    }
//Test case 7: Tile holds Chest should not be walkable
@Test
    public void testIsWalkable_Chest() {
        map.getGrid()[3][3] = new Chest("gold chest");
        assertFalse(map.isWalkable(3, 3), "Tile with Chest should not be walkable");
    }
//Test case 8: Tile holds a non-blocking item should be walkable
@Test
    public void testIsWalkable_NonBlockingItem() {
       
    GenericItem gem = new GenericItem("gem");
    gem.setTileX(0);
    gem.setTileY(0);
    map.addObject(gem);
    assertTrue(map.isWalkable(0, 0), "Tile with non-blocking item should be walkable");
    }


    
}
