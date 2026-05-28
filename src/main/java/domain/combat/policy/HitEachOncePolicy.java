package domain.combat.policy;

import java.util.HashSet;
import java.util.Set;

import domain.character.Character;
import domain.combat.Hitbox;

/**
 * Each target can be hit at most once during the hitbox's lifetime.
 * Use for swept melee arcs: the hitbox lingers for the swing window
 * and can damage multiple enemies, but each enemy only takes one hit
 * per swing.
 *
 * Holds per-target state, so a new instance is required per hitbox
 * (do not share across hitboxes).
 */
public class HitEachOncePolicy implements HitPolicy {

    private final Set<Character> alreadyHit = new HashSet<>();

    @Override
    public boolean shouldDamage(Hitbox hitbox, Character target) {
        return !alreadyHit.contains(target);
    }

    @Override
    public boolean expireAfterHit(Hitbox hitbox, Character target) {
        alreadyHit.add(target);
        return false;
    }
}