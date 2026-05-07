package domain.status;

import domain.character.Character;
import domain.world.World;

/**
 * A time-bound or condition-bound piece of behavior attached to a Character.
 * Statuses are ticked each frame by StatusTickSystem and removed when expired.
 */
public interface Status {

    /**
     * Called every frame. Update internal timers or apply over-time effects here.
     */
    void tick(double deltaTime, Character owner, World world);

    /**
     * Whether this status should be removed from its owner's container.
     * Checked after every tick.
     */
    boolean isExpired();

    /**
     * Called exactly once, right before the status is removed.
     * Use this for cleanup that must run regardless of why removal happened
     * (natural expiry, dispel effect, owner death, etc.).
     */
    void onExpire(Character owner, World world);
}