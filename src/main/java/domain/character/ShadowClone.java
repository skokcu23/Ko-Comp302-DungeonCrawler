package domain.character;

import domain.motion.MotionObserver;
import domain.world.World;

/**
 * A temporary copy of the Hero that mirrors the hero's intended motion
 * inverted on both axes. Lasts 7 seconds via LifetimeStatus attached at
 * spawn time, takes no damage, and performs no attacks.
 *
 * The clone reacts to the hero's *intended* velocity (pre-collision),
 * not realized velocity, so it tries to move based on player input even
 * if the hero is blocked by a wall. It then runs through World's motion
 * integration independently, so its own walls block it.
 *
 * Lifecycle:
 *   - Constructed by SpawnCloneEffect.
 *   - Subscribed to the hero by World.spawnEntity (via attach()).
 *   - Unsubscribed when removed by World.removeEntity (via detach()).
 *
 * The attach/detach split (rather than constructor side effects) avoids
 * leaking 'this' before construction completes.
 */
public class ShadowClone extends Character implements MotionObserver {

    private final Hero hero;
    private final World world;

    public ShadowClone(Hero hero, World world) {
        this.hero = hero;
        this.world = world;
    }

    @Override
    public void onHeroMotion(double heroVx, double heroVy, double deltaTime) {
        // Mirror inverted: hero up → clone down, hero left → clone right.
        setVx(-heroVx);
        setVy(-heroVy);

        // Integrate motion through World so wall collisions for the
        // clone are checked at the clone's own position, independently
        // of the hero's collision check.
        world.moveCharacter(this, deltaTime);
    }

    /** Subscribes this clone to its hero. Called by World.spawnEntity. */
    public void attach() {
        hero.addMotionObserver(this);
    }

    /** Unsubscribes this clone from its hero. Called by World.removeEntity. */
    public void detach() {
        hero.removeMotionObserver(this);
    }

    public Hero getHero() {
        return hero;
    }
}