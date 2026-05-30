package controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.GameConfig;
import domain.character.Hero;
import domain.character.Stats;
import domain.gameobjects.Inventory;
import domain.gameobjects.MeleeWeapon;
import domain.status.AttackCooldownStatus;
import domain.world.Map;
import factory.CharacterFactory;
import factory.GameObjectFactory;
import persistance.PersistenceManager;

/**
 * Tests that map clicks correctly invoke the hero attack flow:
 * - spawn a hitbox in the world
 * - apply attack cooldown to the hero
 * - charge attack energy cost
 * - silently no-op when on cooldown or out of energy
 *
 * This replaces the older tests that expected clicks to resolve to
 * enemy targets. Combat no longer goes through the click resolver;
 * the hitbox system handles damage.
 */
class PlayManagerAttackTest {

        private PlayManager playManager;
        private Hero hero;

        @BeforeEach
        void setUp() {
                GameObjectFactory gof = new GameObjectFactory();
                CharacterFactory cf = new CharacterFactory();
                PersistenceManager pm = new PersistenceManager(gof);
                MovementManager mm = new MovementManager();
                playManager = new PlayManager(cf, pm, mm, gof);

                Map map = new Map(20, 20);
                mm.setMap(map);

                hero = new Hero();
                Stats heroStats = new Stats();
                heroStats.setStr(10);
                heroStats.setHp(30);
                heroStats.setEnergy(50);
                hero.setStats(heroStats);
                hero.placeAtTile(10, 10);
                hero.setInventory(new Inventory());

                MeleeWeapon sword = new MeleeWeapon("sword", 5, 0.6);
                hero.getInventory().addItem(sword);
                hero.setEquippedWeapon(sword);

                playManager.loadGame(map, hero);
        }

        @Test
        void heroAttackToward_spawnsHitboxInWorld() {
                int hitboxesBefore = playManager.getHitboxes().size();

                playManager.heroAttackToward(
                                (int) (hero.getX() + GameConfig.TILE_SIZE),
                                (int) hero.getY());

                assertEquals(hitboxesBefore + 1, playManager.getHitboxes().size(),
                                "Map click with equipped weapon should spawn one hitbox");
                assertNotNull(playManager.getHitboxes().get(0).getAttacker(),
                                "Hitbox should track its attacker");
                assertEquals(hero, playManager.getHitboxes().get(0).getAttacker());
        }

        @Test
        void heroAttackToward_appliesAttackCooldown() {
                playManager.heroAttackToward(
                                (int) (hero.getX() + GameConfig.TILE_SIZE),
                                (int) hero.getY());

                assertTrue(hero.getStatusContainer().hasStatus(AttackCooldownStatus.class),
                                "Attack should apply cooldown status to hero");
        }

        @Test
        void heroAttackToward_chargesEnergy() {
                int energyBefore = hero.getStats().getEnergy();

                playManager.heroAttackToward(
                                (int) (hero.getX() + GameConfig.TILE_SIZE),
                                (int) hero.getY());

                assertEquals(energyBefore - GameConfig.ATTACK_ENERGY_COST,
                                hero.getStats().getEnergy(),
                                "Attack should deduct ATTACK_ENERGY_COST from hero energy");
        }

        @Test
        void heroAttackToward_doesNothing_whenOnCooldown() {
                // First attack succeeds.
                playManager.heroAttackToward(
                                (int) (hero.getX() + GameConfig.TILE_SIZE),
                                (int) hero.getY());

                int hitboxCountAfterFirst = playManager.getHitboxes().size();
                int energyAfterFirst = hero.getStats().getEnergy();

                // Second attack while on cooldown — should be a no-op.
                playManager.heroAttackToward(
                                (int) (hero.getX() + GameConfig.TILE_SIZE),
                                (int) hero.getY());

                assertEquals(hitboxCountAfterFirst, playManager.getHitboxes().size(),
                                "Second attack on cooldown must not spawn another hitbox");
                assertEquals(energyAfterFirst, hero.getStats().getEnergy(),
                                "Second attack on cooldown must not charge energy");
        }

        @Test
        void heroAttackToward_doesNothing_whenOutOfEnergy() {
                hero.getStats().setEnergy(0);

                int hitboxesBefore = playManager.getHitboxes().size();
                playManager.heroAttackToward(
                                (int) (hero.getX() + GameConfig.TILE_SIZE),
                                (int) hero.getY());

                assertEquals(hitboxesBefore, playManager.getHitboxes().size(),
                                "Attack with no energy must not spawn a hitbox");
        }
}