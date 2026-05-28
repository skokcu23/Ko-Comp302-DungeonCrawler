package domain.combat.motion;

import domain.combat.Hitbox;

/**
 * Updates a hitbox's position over time. Decoupled from the hitbox
 * itself so motion behaviors can be mixed with any shape.
 *
 * Implementations should mutate the hitbox's position fields directly.
 * Do not read or change damage, shape, or lifetime — those are
 * managed elsewhere.
 */
public interface HitboxMotion {

    void tick(double deltaTime, Hitbox hitbox);
}