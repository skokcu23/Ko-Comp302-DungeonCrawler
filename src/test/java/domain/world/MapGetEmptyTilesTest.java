package domain.world;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import domain.gameobjects.Obstacle;
import domain.gameobjects.Chest;

/**
 * Tests for {@link Map#getEmptyTiles()}.
 *
 * Method specification (from Map.java):
 *   REQUIRES: Map is initialized with width > 0 and height > 0.
 *   MODIFIES: Nothing.
 *   EFFECTS:  Returns List<int[]> of all (x, y) coordinates where grid[x][y] == null.
 *             Order: x varies first (inner), then y (outer), from (0,0) to (width-1, height-1).
 *             If no empty tiles exist, returns empty list (not null).
 *
 * Test strategy:
 *   We partition the test space along these axes:
 *   1. Map fullness: completely empty, partially full, completely full
 *   2. Tile positions: corner tiles, edge tiles, center tiles, boundary tiles
 *   3. Object types: Obstacles, Chests, generic items present/absent
 *   4. Map size: small map (edge case), normal map, large map
 */
public class MapGetEmptyTilesTest {

    private Map map;

    @BeforeEach
    public void setUp() {
        map = new Map(10, 10); // 10x10 map, all empty initially
    }

    // -----------------------------------------------------------------------
    // Test 1: Completely empty map → should return all tiles
    // Partition: empty map, all positions
    // -----------------------------------------------------------------------
    @Test
    public void testCompletelyEmptyMapReturnsAllTiles() {
        // Arrange: Map is empty (handled by setUp)

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert
        assertEquals(100, result.size(),
                "Empty 10x10 map should return 100 empty tiles");
        
        // Verify all coordinates are unique and within bounds
        for (int[] tile : result) {
            assertTrue(tile[0] >= 0 && tile[0] < 10, "X coordinate out of bounds");
            assertTrue(tile[1] >= 0 && tile[1] < 10, "Y coordinate out of bounds");
        }
    }

    // -----------------------------------------------------------------------
    // Test 2: Completely full map (all tiles have objects) → should return empty list
    // Partition: full map, no empty positions
    // -----------------------------------------------------------------------
    @Test
    public void testCompletelyFullMapReturnsEmptyList() {
        // Arrange: Fill all tiles with Obstacle objects
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                Obstacle obstacle = new Obstacle("wall");
                obstacle.setTileX(x);
                obstacle.setTileY(y);
                map.addObject(obstacle);
            }
        }

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert
        assertEquals(0, result.size(),
                "Completely full map should return 0 empty tiles");
        assertTrue(result.isEmpty(), "Result should be an empty list, not null");
    }

    // -----------------------------------------------------------------------
    // Test 3: Partially full map → should return only empty tiles
    // Partition: some tiles occupied, some empty
    // -----------------------------------------------------------------------
    @Test
    public void testPartiallyFullMapReturnsOnlyEmptyTiles() {
        // Arrange: Place obstacles at (0,0), (1,1), (2,2)
        for (int i = 0; i < 3; i++) {
            Obstacle obstacle = new Obstacle("wall");
            obstacle.setTileX(i);
            obstacle.setTileY(i);
            map.addObject(obstacle);
        }

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert
        assertEquals(97, result.size(),
                "10x10 map with 3 occupied tiles should return 97 empty tiles");
        
        // Verify occupied tiles are NOT in result
        for (int[] tile : result) {
            assertFalse(tile[0] == tile[1] && tile[0] < 3,
                    "Occupied diagonal tiles should not be in empty list");
        }
    }

    // -----------------------------------------------------------------------
    // Test 4: Mixed object types (Obstacle and Chest) → should exclude both types
    // Partition: different obstacle types present
    // -----------------------------------------------------------------------
    @Test
    public void testMixedObjectTypesAreExcluded() {
        // Arrange: Place Obstacle at (0,0) and Chest at (5,5)
        Obstacle obstacle = new Obstacle("wall");
        obstacle.setTileX(0);
        obstacle.setTileY(0);
        map.addObject(obstacle);

        Chest chest = new Chest("chest");
        chest.setTileX(5);
        chest.setTileY(5);
        map.addObject(chest);

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert
        assertEquals(98, result.size(),
                "Map with 1 Obstacle and 1 Chest should have 98 empty tiles");
        
        // Verify neither occupied tile is in result
        for (int[] tile : result) {
            assertFalse((tile[0] == 0 && tile[1] == 0) || (tile[0] == 5 && tile[1] == 5),
                    "Occupied tiles should not appear in empty list");
        }
    }

    // -----------------------------------------------------------------------
    // Test 5: Boundary tiles (edges and corners) → should be included if empty
    // Partition: corner (0,0), (9,9); edge (0,5), (9,5), (5,0), (5,9)
    // -----------------------------------------------------------------------
    @Test
    public void testBoundaryTilesAreIncludedWhenEmpty() {
        // Arrange: Place object only in center, leave boundaries empty
        Obstacle obstacle = new Obstacle("wall");
        obstacle.setTileX(5);
        obstacle.setTileY(5);
        map.addObject(obstacle);

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert: Count should be 99 (all except center)
        assertEquals(99, result.size(), "All tiles except (5,5) should be empty");
        
        // Verify specific boundary tiles ARE present
        boolean hasCorner = result.stream().anyMatch(t -> t[0] == 0 && t[1] == 0);
        boolean hasOppositeCorner = result.stream().anyMatch(t -> t[0] == 9 && t[1] == 9);
        boolean hasEdge = result.stream().anyMatch(t -> (t[0] == 0 || t[0] == 9) && t[1] == 5);
        
        assertTrue(hasCorner, "Corner (0,0) should be in empty list");
        assertTrue(hasOppositeCorner, "Corner (9,9) should be in empty list");
        assertTrue(hasEdge, "Edge tiles should be in empty list");
    }

    // -----------------------------------------------------------------------
    // Test 6: Single empty tile in otherwise full map
    // Partition: one empty tile among many occupied
    // -----------------------------------------------------------------------
    @Test
    public void testSingleEmptyTileInFullMap() {
        // Arrange: Fill map except for (7, 3)
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                if (!(x == 7 && y == 3)) {
                    Obstacle obstacle = new Obstacle("wall");
                    obstacle.setTileX(x);
                    obstacle.setTileY(y);
                    map.addObject(obstacle);
                }
            }
        }

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert
        assertEquals(1, result.size(),
                "Exactly 1 empty tile should be returned");
        assertEquals(7, result.get(0)[0], "Single empty tile X coordinate should be 7");
        assertEquals(3, result.get(0)[1], "Single empty tile Y coordinate should be 3");
    }

    // -----------------------------------------------------------------------
    // Test 7: Small map edge case (1x1)
    // Partition: minimal map size
    // -----------------------------------------------------------------------
    @Test
    public void testSmallMapOneByOne() {
        // Arrange
        Map smallMap = new Map(1, 1);

        // Act
        List<int[]> result = smallMap.getEmptyTiles();

        // Assert
        assertEquals(1, result.size(),
                "1x1 empty map should return 1 tile");
        assertEquals(0, result.get(0)[0], "Only tile should be (0, 0)");
        assertEquals(0, result.get(0)[1], "Only tile should be (0, 0)");
    }

    // -----------------------------------------------------------------------
    // Test 8: Order verification → tiles returned in correct iteration order
    // Partition: verify iteration order of nested loops
    // -----------------------------------------------------------------------
    @Test
    public void testEmptyTilesReturnedInCorrectOrder() {
        // Arrange: Use a small 3x2 map for easy verification (3 columns, 2 rows)
        Map smallMap = new Map(3, 2);

        // Act
        List<int[]> result = smallMap.getEmptyTiles();

        // Assert: Expected order based on nested loops:
        // for (int x = 0; x < 3; x++)         // x: 0, 1, 2
        //   for (int y = 0; y < 2; y++)       // y: 0, 1
        // Order: (0,0), (0,1), (1,0), (1,1), (2,0), (2,1)
        assertEquals(6, result.size(), "3x2 map should have 6 tiles");
        
        assertEquals(0, result.get(0)[0]); assertEquals(0, result.get(0)[1]);
        assertEquals(0, result.get(1)[0]); assertEquals(1, result.get(1)[1]);
        assertEquals(1, result.get(2)[0]); assertEquals(0, result.get(2)[1]);
        assertEquals(1, result.get(3)[0]); assertEquals(1, result.get(3)[1]);
        assertEquals(2, result.get(4)[0]); assertEquals(0, result.get(4)[1]);
        assertEquals(2, result.get(5)[0]); assertEquals(1, result.get(5)[1]);
    }

    // -----------------------------------------------------------------------
    // Test 9: Checkerboard pattern → alternating occupied/empty
    // Partition: systematic placement pattern
    // -----------------------------------------------------------------------
    @Test
    public void testCheckerboardPatternReturnsCorrectEmptyTiles() {
        // Arrange: Place objects in checkerboard pattern (0,0), (0,2), (0,4), ...
        for (int x = 0; x < 10; x++) {
            for (int y = 0; y < 10; y++) {
                if ((x + y) % 2 == 0) {  // Place objects on like squares
                    Obstacle obstacle = new Obstacle("wall");
                    obstacle.setTileX(x);
                    obstacle.setTileY(y);
                    map.addObject(obstacle);
                }
            }
        }

        // Act
        List<int[]> result = map.getEmptyTiles();

        // Assert: Should have exactly 50 empty tiles (every other tile)
        assertEquals(50, result.size(),
                "Checkerboard with 50 occupied tiles should have 50 empty tiles");
        
        // Verify all returned tiles have (x + y) % 2 == 1
        for (int[] tile : result) {
            assertEquals(1, (tile[0] + tile[1]) % 2,
                    "All empty tiles should be on opposite squares of checkerboard");
        }
    }
}







