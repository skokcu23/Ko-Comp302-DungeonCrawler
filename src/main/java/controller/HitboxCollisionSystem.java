package controller;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import domain.character.Character;
import domain.combat.DamageCalculator;
import domain.combat.Hitbox;
import domain.character.StatType;
import domain.world.World;

/**
 * Per-frame system that advances every hitbox in the world, checks for
 * collisions with characters, applies damage, and removes expired
 * hitboxes.
 *
 * The system is the only place where hitbox→character damage
 * resolution happens. The hitbox carries the inputs (attacker, atk);
 * DamageCalculator produces the damage value; the system applies it.
 */
public class HitboxCollisionSystem {

    private final DamageCalculator damageCalculator = new DamageCalculator();

    public void update(double deltaTime, World world) {
        List<Hitbox> snapshot = new ArrayList<>(world.getHitboxes());

        for (Hitbox h : snapshot) {
            h.tick(deltaTime);
            if (h.isExpired())
                continue;

            // Test against every character. Hitbox.canHit handles
            // friendly fire, clone immunity, and shape/policy filtering.
            for (Character c : world.getAllCharacters()) {
                if (h.isExpired())
                    break;
                if (!h.canHit(c))
                    continue;

                int damage = damageCalculator.calculateDamage(h.getAttacker(), h.getAtk(), c);
                c.getStats().modifyBy(StatType.HP, -damage);

                if (c.getStats().getHp() <= 0) {
                    world.removeEntity(c);
                }

                h.registerHit(c); // policy decides whether to expire
            }
        }

        // Reap expired hitboxes.
        Iterator<Hitbox> it = world.getHitboxes().iterator();
        while (it.hasNext()) {
            if (it.next().isExpired())
                it.remove();
        }
    }
}