package controller;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import config.GameConfig;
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

            for (Character c : world.getAllCharacters()) {
                if (h.isExpired())
                    break;
                if (!h.canHit(c))
                    continue;

                // Wall blocking: melee hitboxes can't damage targets behind
                // walls. Projectile hitboxes ignore this (they fly through
                // for now; future work).
                if (h.isBlockedByWalls() && !hasLineOfSight(world.getMap(), h, c)) {
                    continue;
                }

                int damage = damageCalculator.calculateDamage(h.getAttacker(), h.getAtk(), c);
                c.getStats().modifyBy(StatType.HP, -damage);

                if (c.getStats().getHp() <= 0) {
                    world.removeEntity(c);
                }

                h.registerHit(c);
            }
        }

        // Reap expired hitboxes.
        Iterator<Hitbox> it = world.getHitboxes().iterator();
        while (it.hasNext()) {
            if (it.next().isExpired())
                it.remove();
        }
    }

    /**
     * Walks from the hitbox center to the target along a straight line,
     * sampling tiles along the way. Returns false if any sampled tile is
     * a wall (non-walkable). Uses a fixed sample step in pixels.
     */
    private boolean hasLineOfSight(domain.world.Map map, Hitbox h, Character target) {
        if (map == null)
            return true;

        double sx = h.getX();
        double sy = h.getY();
        double tx = target.getX();
        double ty = target.getY();
        double dx = tx - sx;
        double dy = ty - sy;
        double dist = Math.sqrt(dx * dx + dy * dy);
        if (dist < 1)
            return true;

        // Sample every quarter-tile along the line. A wall anywhere on the
        // line blocks the hit.
        double step = GameConfig.TILE_SIZE / 4.0;
        int samples = Math.max(1, (int) (dist / step));
        double stepX = dx / samples;
        double stepY = dy / samples;

        for (int i = 1; i < samples; i++) { // skip i=0 (the hitbox center) and i=samples (the target)
            double px = sx + stepX * i;
            double py = sy + stepY * i;
            int tileX = (int) (px / GameConfig.TILE_SIZE);
            int tileY = (int) (py / GameConfig.TILE_SIZE);
            if (!map.isWalkable(tileX, tileY)) {
                return false;
            }
        }
        return true;
    }
}