package domain.action.Effects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import controller.MovementManager;
import domain.action.ActionContext;
import domain.action.effects.SpawnCloneEffect;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.status.LifetimeStatus;
import domain.world.FakeWorld;
import domain.world.Map;

class SpawnCloneEffectTest {

    private FakeWorld world;
    private Hero hero;
    private SpawnCloneEffect effect;

    @BeforeEach
    void setUp() {
        Map map = new Map(20, 20);
        MovementManager movementManager = new MovementManager();
        movementManager.setMap(map);

        world = new FakeWorld();
        world.setMap(map);
        world.setMovementManager(movementManager);

        hero = new Hero();
        hero.placeAtTile(10, 10);
        world.setHero(hero);

        effect = new SpawnCloneEffect();
    }

    @Test
    void canApply_returnsTrue_whenHeroHasAdjacentSpace() {
        ActionContext ctx = new ActionContext(null, hero, world);
        assertTrue(effect.canApply(ctx));
    }

    @Test
    void apply_addsCloneToWorld() {
        ActionContext ctx = new ActionContext(null, hero, world);
        effect.apply(ctx);

        assertEquals(1, world.getClones().size());
        assertTrue(world.lastSpawnedEntity instanceof ShadowClone);
    }

    @Test
    void apply_attachesLifetimeStatus() {
        ActionContext ctx = new ActionContext(null, hero, world);
        effect.apply(ctx);

        ShadowClone clone = (ShadowClone) world.lastSpawnedEntity;
        assertTrue(clone.getStatusContainer().hasStatus(LifetimeStatus.class));
    }
}
