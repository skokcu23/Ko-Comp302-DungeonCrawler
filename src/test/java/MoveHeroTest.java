
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.MovementManager;
import Controller.PlayManager;
import Domain.Chest;
import Domain.Hero;
import Domain.Item;
import Domain.Map;
import Domain.Obstacle;
import Domain.Stats;
import Technical.GameConfig;

/**
 * Tests for Diagram 6 — Move Hero
 * Flow: PlayManager.moveHero(direction) -> MovementManager.move(char, x, y)
 * -> Map.changePosition(char, x, y)
 */
@DisplayName("Diagram 6: Move Hero")
class MoveHeroTest {

    private Map map;
    private Hero hero;
    private PlayManager playManager;

    @BeforeEach
    void setUp() {
        // Manually set up a simple scenario instead of loading from file
        playManager = new PlayManager();

        // Create map and hero directly for isolated testing
        map = new Map();
        map.initializeEmptyMap();

        hero = new Hero();
        Stats stats = new Stats();
        stats.setHp(GameConfig.HERO_STARTING_HP);
        stats.setEnergy(GameConfig.HERO_STARTING_ENERGY);
        hero.setStats(stats);
        hero.setX(10);
        hero.setY(10);

        // Use reflection-free approach: create MovementManager and wire it
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        // We test MovementManager + Map directly since PlayManager needs file loading
    }

    @Test
    @DisplayName("Move north decreases Y by 1")
    void testMoveNorth() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        int originalY = hero.getY();
        mm.move(hero, hero.getX(), hero.getY() - 1);

        assertEquals(originalY - 1, hero.getY());
        assertEquals(10, hero.getX());
    }

    @Test
    @DisplayName("Move south increases Y by 1")
    void testMoveSouth() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        int originalY = hero.getY();
        mm.move(hero, hero.getX(), hero.getY() + 1);

        assertEquals(originalY + 1, hero.getY());
    }

    @Test
    @DisplayName("Move east increases X by 1")
    void testMoveEast() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        int originalX = hero.getX();
        mm.move(hero, hero.getX() + 1, hero.getY());

        assertEquals(originalX + 1, hero.getX());
    }

    @Test
    @DisplayName("Move west decreases X by 1")
    void testMoveWest() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        int originalX = hero.getX();
        mm.move(hero, hero.getX() - 1, hero.getY());

        assertEquals(originalX - 1, hero.getX());
    }

    @Test
    @DisplayName("Cannot move into an Obstacle (wall)")
    void testCannotMoveIntoWall() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        // Place a wall at (10, 9) — north of hero
        Obstacle wall = new Obstacle();
        wall.setType("wall");
        wall.setX(10);
        wall.setY(9);
        map.addObject(wall);

        mm.move(hero, 10, 9);

        // Hero should NOT have moved
        assertEquals(10, hero.getX());
        assertEquals(10, hero.getY());
    }

    @Test
    @DisplayName("Cannot move into a Chest")
    void testCannotMoveIntoChest() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        Chest chest = new Chest();
        chest.setType("chest");
        chest.setX(11);
        chest.setY(10);
        map.addObject(chest);

        mm.move(hero, 11, 10);

        assertEquals(10, hero.getX());
        assertEquals(10, hero.getY());
    }

    @Test
    @DisplayName("Can move onto a tile with an Item (items don't block)")
    void testCanMoveOntoItem() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        Item potion = new Item();
        potion.setType("potion");
        potion.setX(10);
        potion.setY(9);
        map.addObject(potion);

        mm.move(hero, 10, 9);

        assertEquals(10, hero.getX());
        assertEquals(9, hero.getY());
    }

    @Test
    @DisplayName("Cannot move out of map bounds")
    void testCannotMoveOutOfBounds() {
        MovementManager mm = new MovementManager();
        mm.setMap(map);

        hero.setX(0);
        hero.setY(0);

        mm.move(hero, -1, 0);

        assertEquals(0, hero.getX());
        assertEquals(0, hero.getY());
    }
}
