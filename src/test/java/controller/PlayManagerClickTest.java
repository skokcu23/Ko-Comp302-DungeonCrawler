package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.GameConfig;
import domain.action.Actions;
import domain.action.ClickResult;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.Stats;
import domain.character.enemy.Knight;
import domain.character.enemy.ai.KnightMeleeStrategy;
import domain.gameobjects.GameObject;
import domain.gameobjects.GenericItem;
import domain.gameobjects.Item;
import domain.gameobjects.MeleeWeapon;
import domain.world.Map;
import factory.CharacterFactory;
import factory.GameObjectFactory;
import persistance.PersistenceManager;

/**
 * Tests for PlayManager.clickObject — the entry point for all map and
 * character clicks during gameplay.
 *
 * If the action menu is not appearing for clicks the player thinks
 * should hit, exactly one of these tests should fail and indicate why:
 *
 * - "wrong tile" suspects: clickAtCharacterCenter, clickAtCharacterMidMotion
 * - "tile shadow" suspect: clickEnemyOnSameTileAsItem
 * - "range" suspect: clickEnemyOutsideRange, clickEnemyExactlyAtRangeBoundary
 * - "rounding" suspects: clickEnemyAtTileEdge_*
 *
 * If all pass and the bug still reproduces in-game, the issue is in
 * GameScreen's pixel translation, not in clickObject's logic.
 */
class PlayManagerClickTest {

    private PlayManager playManager;
    private Map map;
    private Hero hero;
    private final int TS = GameConfig.TILE_SIZE;

    @BeforeEach
    void setUp() {
        // Real PlayManager — the click code is what we're testing.
        // We build the cheapest possible setup that exercises the real code.
        GameObjectFactory gof = new GameObjectFactory();
        CharacterFactory cf = new CharacterFactory();
        PersistenceManager pm = new PersistenceManager(gof);
        MovementManager mm = new MovementManager();
        playManager = new PlayManager(cf, pm, mm);

        // Build a simple 20x20 map with no walls, hero at (10,10).
        map = new Map(20, 20);
        mm.setMap(map);

        hero = new Hero();
        hero.placeAtTile(10, 10);
        hero.setInventory(new domain.gameobjects.Inventory());

        // Use loadGame to install the world state into PlayManager.
        playManager.loadGame(map, hero);
    }

    // ============================================================
    // Map-object clicks (the original behavior)
    // ============================================================

    @Test
    void click_returnsItem_whenItemAtClickedTileAndAdjacent() {
        Item potion = (Item) new GameObjectFactory().createObject("potion");
        potion.setTileX(11);
        potion.setTileY(10);
        map.addObject(potion);

        // Click the center of tile (11, 10). Hero is at (10, 10), so adjacent.
        int pixelX = 11 * TS + TS / 2;
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNotNull(result.getTarget());
        assertSame(potion, result.getTarget());
    }

    @Test
    void click_returnsNull_whenItemAtClickedTileButOutsideRange() {
        Item potion = (Item) new GameObjectFactory().createObject("potion");
        potion.setTileX(15);
        potion.setTileY(10);
        map.addObject(potion);

        int pixelX = 15 * TS + TS / 2;
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNull(result.getTarget(), "Item 5 tiles away should be unclickable");
    }

    // ============================================================
    // Character clicks — the new behavior, where bugs likely live
    // ============================================================

    @Test
    void click_returnsEnemy_whenEnemyAtClickedTileCenter() {
        // Most basic case: enemy placed exactly at tile center, click center.
        // If THIS fails, the click flow is fundamentally broken.
        Knight knight = makeKnight();
        knight.placeAtTile(11, 10);
        playManager.spawnEntity(knight);

        int pixelX = 11 * TS + TS / 2;
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNotNull(result.getTarget(), "Click on enemy at tile center should find it");
        assertSame(knight, result.getTarget());
        assertNotNull(result.getActions(), "Enemy should have actions list");
        assertFalse(result.getActions().isEmpty(),
                "Enemy should have at least an attack action");
    }

    @Test
    void click_returnsEnemy_whenClickInTileButNotCenter() {
        // Click anywhere in the enemy's tile, not just center.
        // Tests tile-resolution logic.
        Knight knight = makeKnight();
        knight.placeAtTile(11, 10);
        playManager.spawnEntity(knight);

        // Click upper-left corner of tile (11, 10).
        int pixelX = 11 * TS + 1;
        int pixelY = 10 * TS + 1;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNotNull(result.getTarget(),
                "Click on any pixel in enemy's tile should find enemy");
    }

    @Test
    void click_returnsEnemy_whenClickAtTileEdgeRight() {
        // The pixel at x = (tile+1)*TS - 1 is the rightmost pixel of `tile`.
        // pixel/TS = (tile+1)*TS-1 / TS = tile (integer division). So this
        // pixel still resolves to `tile`. Test that the enemy is found.
        Knight knight = makeKnight();
        knight.placeAtTile(11, 10);
        playManager.spawnEntity(knight);

        int pixelX = 12 * TS - 1; // rightmost pixel of tile 11
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNotNull(result.getTarget(),
                "Click on rightmost pixel of enemy's tile should find enemy");
    }

    @Test
    void click_missesEnemy_whenClickIsOnNextTile() {
        // The pixel at x = (tile+1)*TS resolves to tile+1, the NEXT tile.
        // If the enemy is at `tile`, click should miss. This is the
        // "off by one" boundary check.
        Knight knight = makeKnight();
        knight.placeAtTile(11, 10);
        playManager.spawnEntity(knight);

        int pixelX = 12 * TS; // first pixel of tile 12
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNull(result.getTarget(),
                "Click on tile 12 when enemy is on tile 11 should miss");
    }

    // ============================================================
    // SUSPECT 1 + 5: Mid-motion enemies — the most likely real bug
    // ============================================================

    @Test
    void click_findsEnemy_whenEnemyHasJustEnteredNewTile() {
        // Enemy was at tile 11 but has moved 1 pixel into tile 12.
        // Visually, the sprite is mostly still in tile 11 (only 1px into 12).
        // But getTileX() returns 12 because of int truncation.
        // Player intuitively clicks on what looks like tile 11.
        // What happens?
        Knight knight = makeKnight();
        // Place at tile 12 + 0.5 (just past the boundary into 12).
        knight.placeAtTile(12, 10);
        knight.setX(12.0 * TS + 0.5); // 1 pixel-fraction past the boundary
        playManager.spawnEntity(knight);

        // Click visually-appropriate pixel (looks like tile 11 sprite area).
        int pixelXLooksLikeTile11 = 12 * TS - 5; // 5px before tile boundary
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelXLooksLikeTile11, pixelY);

        // This is EXPECTED to return null with current code, because:
        // knight.getTileX() == 12
        // click resolves to tile 11
        // findCharacterAt(11, 10) returns null
        // If the player feels "the menu sometimes doesn't appear,"
        // THIS is the most likely cause.
        // The test asserts the current (buggy) behavior so when you fix it,
        // this test will fail and prompt you to update it.
        assertNull(result.getTarget(),
                "Documented bug: clicking the visual sprite area of an "
                        + "enemy mid-motion misses if the click pixel is on a "
                        + "different tile than the enemy's getTileX.");
    }

    @Test
    void click_findsEnemy_whenEnemyHasJustEnteredNewTile_clickInActualTile() {
        // Sanity check: when you click on the enemy's *actual* current tile
        // (not where the sprite visually overlaps), it works.
        Knight knight = makeKnight();
        knight.placeAtTile(11, 10); // adjacent to hero
        knight.setX(11.0 * TS + 0.5); // just barely entered tile 11
        playManager.spawnEntity(knight);

        int pixelX = 11 * TS + 5; // safely in tile 11
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNotNull(result.getTarget(),
                "Click on enemy's actual tile should always find it");
    }

    // ============================================================
    // SUSPECT 3: Map object shadows character
    // ============================================================

    @Test
    void click_returnsItem_whenEnemyAndItemOnSameTile() {
        // If a knight is standing on a key, clicking that tile should
        // return... what? Current code returns the map object first,
        // ignoring the character. Test documents this.
        Item key = new GenericItem("key");
        key.setTileX(11);
        key.setTileY(10);
        map.addObject(key);

        Knight knight = makeKnight();
        knight.placeAtTile(11, 10);
        playManager.spawnEntity(knight);

        int pixelX = 11 * TS + TS / 2;
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        // Current behavior: map object wins. The enemy is not findable
        // when standing on an item. This is probably wrong gameplay-wise:
        // the player can't attack the knight until it moves off the key.
        assertSame(key, result.getTarget(),
                "Documented behavior: map object shadows character on same tile. "
                        + "Player must wait for knight to leave the tile to attack it.");
    }

    // ============================================================
    // SUSPECT 4: Range boundary
    // ============================================================

    @Test
    void click_findsEnemy_whenEnemyOnAdjacentTile() {
        // 8 directions of adjacency, all should work.
        int[][] offsets = {
                { -1, -1 }, { 0, -1 }, { 1, -1 },
                { -1, 0 }, { 1, 0 },
                { -1, 1 }, { 0, 1 }, { 1, 1 }
        };
        for (int[] off : offsets) {
            Knight knight = makeKnight();
            int tx = 10 + off[0];
            int ty = 10 + off[1];
            knight.placeAtTile(tx, ty);
            playManager.spawnEntity(knight);

            int pixelX = tx * TS + TS / 2;
            int pixelY = ty * TS + TS / 2;
            ClickResult result = playManager.clickObject(pixelX, pixelY);

            assertNotNull(result.getTarget(),
                    "Adjacent enemy at offset (" + off[0] + "," + off[1] + ") should be clickable");

            // Clean up for next iteration.
            playManager.removeEntity(knight);
        }
    }

    @Test
    void click_missesEnemy_whenEnemyExactlyTwoTilesAway() {
        Knight knight = makeKnight();
        knight.placeAtTile(12, 10); // 2 tiles east of hero
        playManager.spawnEntity(knight);

        int pixelX = 12 * TS + TS / 2;
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        assertNull(result.getTarget(),
                "Enemy 2 tiles away should be outside range");
    }

    // ============================================================
    // ShadowClone clicks — same machinery, different list
    // ============================================================

    @Test
    void click_findsClone_whenCloneAtClickedTile() {
        ShadowClone clone = new ShadowClone(hero, playManager);
        clone.placeAtTile(11, 10);
        playManager.spawnEntity(clone);

        int pixelX = 11 * TS + TS / 2;
        int pixelY = 10 * TS + TS / 2;

        ClickResult result = playManager.clickObject(pixelX, pixelY);

        // Per spec, clones don't take damage; whether they should be
        // clickable for actions is undefined. This test documents the
        // current behavior — finds the clone, returns its (empty)
        // action list.
        assertSame(clone, result.getTarget(),
                "Click on clone tile should find the clone");
    }

    // ============================================================
    // helpers
    // ============================================================

    private Knight makeKnight() {
        Knight k = new Knight();
        k.setType("Knight");
        k.setAIStrategy(new KnightMeleeStrategy());
        k.addAction(Actions.HERO_ATTACK);
        Stats s = new Stats();
        s.setHp(20);
        k.setStats(s);
        return k;
    }
}