
import Controller.MovementManager;
import Domain.*;
import Domain.Character;
import Technical.GameConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GridCollisionTest {

    private Map map;
    private Hero hero;
    private MovementManager movementManager;
    private GameObjectFactory factory;

    @BeforeEach
    void setup() {
        map = new Map(10, 10);
        map.initializeEmptyMap();
        factory = new GameObjectFactory();
        movementManager = new MovementManager();
        movementManager.setMap(map);
    }

    private void resetHero(int tileX, int tileY) {
        hero = new Hero();
        Stats stats = new Stats();
        stats.setHp(17);
        hero.setStats(stats);
        hero.placeAtTile(tileX, tileY);
    }

    @Test
    void heroMovesOnEmptyFloor() {
        resetHero(5, 5);
        double startX = hero.getX();

        hero.setVx(hero.getSpeed());
        hero.setVy(0);
        movementManager.moveChar(hero, 0.016);

        assertTrue(hero.getX() > startX, "Hero should move right on empty floor");
    }

    @Test
    void heroStopsAtWall() {
        GameObject wall = factory.createObject("wall");
        wall.setTileX(6);
        wall.setTileY(5);
        map.addObject(wall);

        resetHero(5, 5);

        for (int i = 0; i < 120; i++) {
            hero.setVx(hero.getSpeed());
            movementManager.moveChar(hero, 0.016);
        }

        assertTrue(hero.getTileX() <= 5, "Hero should not enter wall tile");
    }

    @Test
    void heroStopsAtChest() {
        GameObject chest = factory.createObject("chest");
        chest.setTileX(6);
        chest.setTileY(5);
        map.addObject(chest);

        resetHero(5, 5);

        for (int i = 0; i < 120; i++) {
            hero.setVx(hero.getSpeed());
            movementManager.moveChar(hero, 0.016);
        }

        assertTrue(hero.getTileX() <= 5, "Hero should not enter chest tile");
    }

    @Test
    void heroWalksOverItem() {
        GameObject key = factory.createObject("key");
        key.setTileX(6);
        key.setTileY(5);
        map.addObject(key);

        resetHero(5, 5);

        for (int i = 0; i < 120; i++) {
            hero.setVx(hero.getSpeed());
            movementManager.moveChar(hero, 0.016);
        }

        assertTrue(hero.getTileX() > 5, "Hero should walk over item tile");
    }

    @Test
    void heroStopsAtMapBoundary() {
        resetHero(1, 1);

        for (int i = 0; i < 120; i++) {
            hero.setVx(-hero.getSpeed());
            movementManager.moveChar(hero, 0.016);
        }

        double halfTile = GameConfig.TILE_SIZE / 2.0;
        assertTrue(hero.getX() >= halfTile, "Hero should not go past map boundary");
    }

    @Test
    void heroMovesDiagonally() {
        resetHero(5, 5);
        double startX = hero.getX();
        double startY = hero.getY();

        hero.setVx(hero.getSpeed() * GameConfig.DIAGONAL_FACTOR);
        hero.setVy(hero.getSpeed() * GameConfig.DIAGONAL_FACTOR);
        movementManager.moveChar(hero, 0.016);

        assertTrue(hero.getX() > startX, "Hero should move on X axis");
        assertTrue(hero.getY() > startY, "Hero should move on Y axis");
    }
}