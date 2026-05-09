package domain.status;

import domain.character.Character;
import domain.world.World;

/**
 * Marks a character as recovering from a recent attack. While this
 * status is on the character's status container, attack effects'
 * preconditions fail — the attacker can't strike again until the
 * cooldown expires.
 *
 * Same shape as LifetimeStatus, but does NOT remove its owner on
 * expiry. The owner stays alive; only the marker disappears.
 */
public class AttackCooldownStatus implements Status {

    private double timeRemaining;

    public AttackCooldownStatus(double durationSeconds) {
        if (durationSeconds <= 0) {
            throw new IllegalArgumentException("Cooldown must be positive");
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
        // No cleanup. Status disappears, character continues normally.
    }
}