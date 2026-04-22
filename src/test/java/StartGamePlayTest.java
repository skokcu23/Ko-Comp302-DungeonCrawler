
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import Controller.PlayManager;
import Domain.Hero;
import Domain.Map;
import Domain.Obstacle;
import Domain.Stats;
import Domain.Tile;
import Technical.GameConfig;

/**
 * Tests for Diagram 5 — Start GamePlay (Initialize and Place Characters)
 * Flow: PlayManager.startGame(mapID) -> CharacterFactory.initializeCharacters()
 * -> loadMap -> Map.placeCharacter() -> startGamePlay()
 */
@DisplayName("Diagram 5: Start GamePlay")
class StartGamePlayTest {

    private PlayManager playManager;
    private String testMapFile = "1";

    @BeforeEach
    void setUp() throws IOException {
        playManager = new PlayManager();

        // Create a simple map file named "1" (the mapID)
        String json = "{\n" +
                "  \"width\": 32,\n" +
                "  \"height\": 32,\n" +
                "  \"objects\": [\n" +
                "    {\"name\": \"wall\", \"type\": \"wall\", \"x\": 0, \"y\": 0}\n" +
                "  ]\n" +
                "}";

        try (FileWriter writer = new FileWriter(testMapFile)) {
            writer.write(json);
        }
    }

    @Test
    @DisplayName("startGame creates a hero with correct starting stats")
    void testHeroCreatedWithCorrectStats() {
        playManager.startGame(1);
        Hero hero = playManager.getHero();

        assertNotNull(hero, "Hero should be created");
        Stats stats = hero.getStats();
        assertEquals(GameConfig.HERO_STARTING_HP, stats.getHp());
        assertEquals(GameConfig.HERO_STARTING_MANA, stats.getMana());
        assertEquals(GameConfig.HERO_STARTING_DEF, stats.getDef());
        assertEquals(GameConfig.HERO_STARTING_ENERGY, stats.getEnergy());
        assertTrue(stats.getStr() >= GameConfig.HERO_MIN_STR && stats.getStr() <= GameConfig.HERO_MAX_STR,
                "STR should be between " + GameConfig.HERO_MIN_STR + " and " + GameConfig.HERO_MAX_STR);
    }

    @Test
    @DisplayName("startGame loads the map")
    void testMapIsLoaded() {
        playManager.startGame(1);
        Map map = playManager.getCurrentMap();

        assertNotNull(map, "Map should be loaded");
    }

    @Test
    @DisplayName("Hero is placed at a valid position on the map")
    void testHeroPlacedOnMap() {
        playManager.startGame(1);
        Hero hero = playManager.getHero();

        assertTrue(hero.getX() >= 0 && hero.getX() < GameConfig.MAP_DEFAULT_WIDTH);
        assertTrue(hero.getY() >= 0 && hero.getY() < GameConfig.MAP_DEFAULT_HEIGHT);
    }

    @Test
    @DisplayName("Hero is not placed on an occupied tile")
    void testHeroNotOnOccupiedTile() {
        playManager.startGame(1);
        Hero hero = playManager.getHero();
        Map map = playManager.getCurrentMap();

        // The wall is at (0,0), hero should not be there
        // (unless by very rare chance the only empty spot left is not (0,0))
        Tile heroTile = map.getTile(hero.getX(), hero.getY());
        // Hero tile should either be empty or have a walkable object
        // Since placeCharacter picks from empty tiles, the tile's occupant should be
        // null
        assertTrue(heroTile.isEmpty() || !(heroTile.getOccupant() instanceof Obstacle),
                "Hero should not be placed on an obstacle tile");
    }

    @Test
    @DisplayName("Hero has an empty inventory at start")
    void testHeroStartsWithEmptyInventory() {
        playManager.startGame(1);
        Hero hero = playManager.getHero();

        assertNotNull(hero.getInventory());
        assertTrue(hero.getInventory().isEmpty());
    }

    @org.junit.jupiter.api.AfterEach
    void cleanup() {
        new File(testMapFile).delete();
    }
}
