package domain.combat.policy;

import domain.character.Character;
import domain.combat.Hitbox;

/**
 * Decides what happens to the hitbox after damaging a target.
 * Implementations track per-target hit state (e.g. "already hit") and
 * tell the collision system whether the hitbox should expire.
 */
public interface HitPolicy {

    /**
     * Should the given target be damaged by this hitbox right now?
     * Policies that hit each target once may return false on second
     * contact with the same target.
     */
    boolean shouldDamage(Hitbox hitbox, Character target);

    /**
     * Should the hitbox die immediately after damaging this target?
     * Single-hit projectiles (arrows) return true; swept arcs return
     * false (continue hitting others within the same swing).
     */
    boolean expireAfterHit(Hitbox hitbox, Character target);
}