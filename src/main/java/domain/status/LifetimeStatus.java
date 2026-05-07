package domain.status;

import domain.character.Character;
import domain.world.World;

/**
 * Removes its owner from the world after a fixed duration.
 * Used for time-bound entities like the Shadow Clone.
 */
public class LifetimeStatus implements Status {

    private double timeRemaining;

    public LifetimeStatus(double durationSeconds) {
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Lifetime must be positive");
        }
        this.timeRemaining = durationSeconds;
    }

    @Override
    public void tick(double deltaTime, Character owner, World world) {
        timeRemaining -= deltaTime;
    }

    @Override
    public boolean isExpired() {
        return timeRemaining <= 0;
    }

    @Override
    public void onExpire(Character owner, World world) {
        world.removeEntity(owner);
    }
}