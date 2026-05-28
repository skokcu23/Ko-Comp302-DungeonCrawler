package domain.combat.motion;

import domain.combat.Hitbox;

/**
 * Motion strategy that doesn't move. The hitbox stays where it was
 * spawned for its entire lifetime.
 *
 * Use for melee swings (arc appears in place during swing window),
 * area effects (poison cloud lingering on a tile), traps.
 */
public class StaticMotion implements HitboxMotion {

    @Override
    public void tick(double deltaTime, Hitbox hitbox) {
        // Intentionally empty.
    }
}