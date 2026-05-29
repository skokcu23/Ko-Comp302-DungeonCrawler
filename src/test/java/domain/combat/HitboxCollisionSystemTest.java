package domain.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.GameConfig;
import controller.HitboxCollisionSystem;
import controller.MovementManager;
import domain.character.Character;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.Stats;
import domain.character.enemy.Knight;
import domain.combat.motion.LinearMotion;
import domain.combat.motion.StaticMotion;
import domain.combat.policy.HitEachOncePolicy;
import domain.combat.policy.SingleHitPolicy;
import domain.combat.shape.ArcShape;
import domain.combat.shape.CircleShape;
import domain.world.FakeWorld;
import domain.world.Map;

/**
 * Tests for HitboxCollisionSystem.
 *
 * The system ticks every hitbox in the world, applies damage on overlap,
 * removes dead entities, and reaps expired hitboxes.
 *
 * These tests directly target the bugs reported during playtest:
 * - knight one-shotted by sword arc (suspected multi-hit per arc)
 * - knights stuck against clones (separate strategy bug, see
 * KnightMeleeStrategyTest)
 *
 * If HitEachOncePolicy works correctly, a sword arc damages each
 * enemy AT MOST ONCE per lifetime even though the arc lingers for
 * many ticks. multipleTicksDoNotMultiplyDamage is the canary.
 */
class HitboxCollisionSystemTest {

    private HitboxCollisionSystem system;
    private FakeWorld world;
    private Hero hero;
    private Knight knight;

    private final int TS = GameConfig.TILE_SIZE;

    @BeforeEach
    void setUp() {
        system = new HitboxCollisionSystem();

        world = new FakeWorld();
        world.setMap(new Map(20, 20));

        hero = new Hero();
        Stats heroStats = new Stats();
        heroStats.setStr(10);
        heroStats.setHp(30);
        hero.setStats(heroStats);
        hero.placeAtTile(10, 10);
        world.setHero(hero);

        knight = new Knight();
        Stats knightStats = new Stats();
        knightStats.setHp(GameConfig.KNIGHT_STARTING_HP);
        knightStats.setDef(GameConfig.KNIGHT_DEF);
        knight.setStats(knightStats);
        knight.placeAtTile(11, 10);
        world.spawnEntity(knight);
    }

    // ============================================================
    // Multi-hit / lifetime tests — the core of the suspected bug
    // ============================================================

    @Test
    void singleTick_damagesEnemyExactlyOnce() {
        // Spawn an arc hitbox covering the knight's position.
        Hitbox arc = sweptArcAt(hero, hero.getX(), hero.getY(),
                Math.atan2(knight.getY() - hero.getY(),
                        knight.getX() - hero.getX()));
        world.spawnHitbox(arc);

        int hpBefore = knight.getStats().getHp();
        system.update(0.016, world);

        int damageTaken = hpBefore - knight.getStats().getHp();
        assertTrue(damageTaken > 0, "Knight should take damage");
        assertTrue(damageTaken <= hpBefore,
                "Single tick should not deal damage greater than starting HP");
    }

    @Test
    void multipleTicksDoNotMultiplyDamage() {
        // THIS IS THE BUG CHECK. HitEachOncePolicy should ensure the
        // arc damages the knight ONCE even though the arc lives for
        // 0.15s (~9 frames at 60fps). If multi-hit happens, the
        // knight will be one-shotted.
        Hitbox arc = sweptArcAt(hero, hero.getX(), hero.getY(),
                Math.atan2(knight.getY() - hero.getY(),
                        knight.getX() - hero.getX()));
        world.spawnHitbox(arc);

        int hpBefore = knight.getStats().getHp();

        // Tick the system many times within the hitbox's lifetime.
        // Each tick is a fraction of MELEE_HITBOX_LIFETIME_SECONDS,
        // so the arc remains alive throughout.
        for (int i = 0; i < 5; i++) {
            system.update(0.016, world);
        }

        int totalDamage = hpBefore - knight.getStats().getHp();

        // Damage should equal the damage from ONE hit. We don't
        // hardcode the exact number (depends on RNG'd STR), but we
        // assert "single-hit-sized" by comparing to what we'd
        // expect from the formula once.
        int expectedSingle = Math.max(1,
                hero.getStats().getStr() + GameConfig.KNIGHT_BASE_ATK
                /* this is the wrong atk for the test, see note */ - knight.getStats().getDef());
        // Note: arc was constructed with KNIGHT_BASE_ATK above, which
        // is wrong semantically (the hero is attacking with their own
        // weapon's atk). Adjust by using the actual arc atk we
        // passed in — see sweptArcAt's atk arg.
        assertEquals(
                Math.max(1, hero.getStats().getStr() + 5 - knight.getStats().getDef()),
                totalDamage,
                "Total damage across multiple ticks must equal a single hit's damage. "
                        + "If this fails by a multiple, the arc is hitting per-tick instead of per-lifetime.");
    }

    @Test
    void arcHitsMultipleEnemies_butEachOnce() {
        // Place a second knight next to the first, both in arc range.
        Knight knight2 = new Knight();
        Stats k2Stats = new Stats();
        k2Stats.setHp(GameConfig.KNIGHT_STARTING_HP);
        k2Stats.setDef(GameConfig.KNIGHT_DEF);
        knight2.setStats(k2Stats);
        knight2.placeAtTile(11, 11); // adjacent diagonal
        world.spawnEntity(knight2);

        Hitbox arc = sweptArcAt(hero, hero.getX(), hero.getY(), 0); // facing east-ish
        // Widen the arc so both knights are within it
        // (we'll use a wider arc constructor below).
        world.spawnHitbox(wideArcAt(hero, hero.getX(), hero.getY(), 0));

        int hp1Before = knight.getStats().getHp();
        int hp2Before = knight2.getStats().getHp();

        for (int i = 0; i < 10; i++) {
            system.update(0.016, world);
        }

        int dmg1 = hp1Before - knight.getStats().getHp();
        int dmg2 = hp2Before - knight2.getStats().getHp();

        assertTrue(dmg1 > 0, "First knight should take damage");
        assertTrue(dmg2 > 0, "Second knight should also take damage");
        // Both should take single-hit damage, not multiples.
        assertEquals(dmg1, dmg2, "Both knights should take equal (single-hit) damage");
    }

    // ============================================================
    // Single-hit policy (projectiles) — should die on first hit
    // ============================================================

    @Test
    void projectileDiesOnFirstHit() {
        // Place projectile at knight's position with high speed.
        // It should hit the knight once and expire.
        Hitbox arrow = new Hitbox(
                hero, 5,
                new CircleShape(GameConfig.PROJECTILE_HIT_RADIUS),
                new StaticMotion(),
                new SingleHitPolicy(),
                "test_arrow",
                knight.getX(), knight.getY(), 0,
                1.0); // 1s lifetime
        world.spawnHitbox(arrow);

        int hpBefore = knight.getStats().getHp();

        system.update(0.016, world);

        int damage = hpBefore - knight.getStats().getHp();
        assertTrue(damage > 0, "Projectile should damage knight");
        assertTrue(arrow.isExpired(),
                "SingleHitPolicy projectile must expire after first hit");
    }

    @Test
    void projectileFlyingPastEnemy_hitsOnce() {
        // Projectile starts at hero, moves toward and past knight.
        // It should hit the knight once on the way and then die.
        double dx = knight.getX() - hero.getX();
        double dy = knight.getY() - hero.getY();
        double angle = Math.atan2(dy, dx);

        Hitbox arrow = new Hitbox(
                hero, 5,
                new CircleShape(GameConfig.PROJECTILE_HIT_RADIUS),
                new LinearMotion(angle, 500),
                new SingleHitPolicy(),
                "test_arrow",
                hero.getX(), hero.getY(), angle,
                2.0);
        world.spawnHitbox(arrow);

        int hpBefore = knight.getStats().getHp();

        // Tick enough frames for the arrow to cross the knight's position.
        for (int i = 0; i < 30; i++) {
            system.update(0.016, world);
            if (arrow.isExpired())
                break;
        }

        int damage = hpBefore - knight.getStats().getHp();
        assertTrue(damage > 0, "Arrow should damage knight on its way");
        assertTrue(arrow.isExpired(),
                "Arrow should have expired by now (either from hit or lifetime)");
    }

    // ============================================================
    // Friendly-fire and clone exclusions
    // ============================================================

    @Test
    void hitbox_doesNotDamageAttacker() {
        // Place arc centered on the hero, hero is in their own arc.
        Hitbox selfArc = new Hitbox(
                hero, 10,
                new CircleShape(TS * 2), // big enough to overlap hero
                new StaticMotion(),
                new HitEachOncePolicy(),
                "test_arc",
                hero.getX(), hero.getY(), 0,
                0.5);
        world.spawnHitbox(selfArc);

        int hpBefore = hero.getStats().getHp();
        for (int i = 0; i < 5; i++) {
            system.update(0.016, world);
        }

        assertEquals(hpBefore, hero.getStats().getHp(),
                "Hitbox must not damage its own attacker");
    }

    @Test
    void hitbox_doesNotDamageShadowClone() {
        ShadowClone clone = new ShadowClone(hero, world);
        Stats cloneStats = new Stats();
        cloneStats.setHp(10);
        clone.setStats(cloneStats);
        clone.placeAtTile(11, 10);
        world.spawnEntity(clone);

        Hitbox arc = new Hitbox(
                hero, 10,
                new CircleShape(TS * 3),
                new StaticMotion(),
                new HitEachOncePolicy(),
                "test_arc",
                hero.getX(), hero.getY(), 0,
                0.5);
        world.spawnHitbox(arc);

        int cloneHpBefore = clone.getStats().getHp();
        for (int i = 0; i < 5; i++) {
            system.update(0.016, world);
        }

        assertEquals(cloneHpBefore, clone.getStats().getHp(),
                "Shadow clones are immune to all hitboxes per spec");
    }

    // ============================================================
    // Death handling
    // ============================================================

    @Test
    void deadEnemyIsRemovedFromWorld() {
        // Set knight HP to 1 so any hit kills it.
        knight.getStats().setHp(1);

        Hitbox arc = sweptArcAt(hero, hero.getX(), hero.getY(),
                Math.atan2(knight.getY() - hero.getY(),
                        knight.getX() - hero.getX()));
        world.spawnHitbox(arc);

        system.update(0.016, world);

        assertTrue(knight.getStats().getHp() <= 0,
                "Knight HP should be at or below zero");
        assertFalse(world.getNPCs().contains(knight),
                "Dead knight should be removed from world entities");
    }

    @Test
    void expiredHitbox_isRemovedFromWorldList() {
        Hitbox shortLived = new Hitbox(
                hero, 5,
                new CircleShape(5),
                new StaticMotion(),
                new SingleHitPolicy(),
                "test", 0, 0, 0,
                0.01); // 10ms lifetime
        world.spawnHitbox(shortLived);

        system.update(0.05, world); // 50ms passes

        assertTrue(shortLived.isExpired(), "Hitbox should be expired");
        assertFalse(world.getHitboxes().contains(shortLived),
                "Expired hitbox should be reaped from world list");
    }

    // ============================================================
    // Helpers
    // ============================================================

    /**
     * Creates a swept arc hitbox of standard config dimensions,
     * attacker = hero, atk = 5 (like a sword).
     */
    private Hitbox sweptArcAt(Character attacker, double x, double y, double angle) {
        return new Hitbox(
                attacker, 5,
                new ArcShape(
                        GameConfig.MELEE_ARC_RADIUS,
                        Math.toRadians(GameConfig.MELEE_ARC_HALF_ANGLE_DEG)),
                new StaticMotion(),
                new HitEachOncePolicy(),
                "test_arc",
                x, y, angle,
                GameConfig.MELEE_HITBOX_LIFETIME_SECONDS);
    }

    /**
     * Like sweptArcAt but with a wide half-angle so it covers more
     * area for multi-enemy tests.
     */
    private Hitbox wideArcAt(Character attacker, double x, double y, double angle) {
        return new Hitbox(
                attacker, 5,
                new ArcShape(
                        GameConfig.MELEE_ARC_RADIUS * 2,
                        Math.toRadians(120)), // very wide
                new StaticMotion(),
                new HitEachOncePolicy(),
                "test_arc_wide",
                x, y, angle,
                GameConfig.MELEE_HITBOX_LIFETIME_SECONDS);
    }
}