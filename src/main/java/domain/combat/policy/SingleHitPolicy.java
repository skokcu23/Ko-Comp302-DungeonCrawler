package domain.combat.policy;

import domain.character.Character;
import domain.combat.Hitbox;

/**
 * Hits one target then expires. The first valid character in the
 * hitbox's path takes damage; the hitbox dies. Use for arrows and
 * single-target projectiles.
 */
public class SingleHitPolicy implements HitPolicy {

    @Override
    public boolean shouldDamage(Hitbox hitbox, Character target) {
        return true; // First valid target hit wins.
    }

    @Override
    public boolean expireAfterHit(Hitbox hitbox, Character target) {
        return true;
    }
}