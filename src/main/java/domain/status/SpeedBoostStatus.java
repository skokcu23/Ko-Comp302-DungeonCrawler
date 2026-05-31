package domain.status;

import domain.character.Character;
import domain.world.World;

/**
 * Temporarily increases the character's movement speed by a fixed bonus,
 * then reverts it when the duration expires.
 * Applied by drinking a green speed potion.
 */
public class SpeedBoostStatus implements Status {

    private final double speedBonus;
    private double timeRemaining;

    public SpeedBoostStatus(double speedBonus, double durationSeconds) {
        if (durationSeconds <= 0)
            throw new IllegalArgumentException("Duration must be positive");
        this.speedBonus = speedBonus;
        this.timeRemaining = durationSeconds;
    }

    /** Called once immediately after the status is added to the container. */
    public void onApply(Character owner) {
        owner.setSpeed(owner.getSpeed() + speedBonus);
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
        owner.setSpeed(owner.getSpeed() - speedBonus);
    }
}
