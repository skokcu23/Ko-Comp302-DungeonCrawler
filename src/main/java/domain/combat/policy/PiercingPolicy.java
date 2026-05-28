package domain.combat.policy;

import domain.character.Character;
import domain.combat.Hitbox;

/**
 * Hits every valid target it touches, multiple times if they linger,
 * never expires from hits. Use for damage-over-time areas like fire
 * patches.
 */
public class PiercingPolicy implements HitPolicy {

    @Override
    public boolean shouldDamage(Hitbox hitbox, Character target) {
        return true;
    }

    @Override
    public boolean expireAfterHit(Hitbox hitbox, Character target) {
        return false;
    }
}
