package Controller;

import java.util.List;

import Domain.Enemy;
import Interfaces.World;

/**
 * Ticks every Character's status container once per frame.
 * This is the only place where statuses get ticked; nothing else should
 * call StatusContainer.tickAll directly.
 */
public class StatusTickSystem {

    public void update(double deltaTime, World world) {
        // Tick the hero first.
        if (world.getHero() != null) {
            world.getHero()
                    .getStatusContainer()
                    .tickAll(deltaTime, world.getHero(), world);
        }

        // Snapshot the enemies list before iterating.
        // A status's onExpire may call world.removeEntity, which mutates
        // the same list we're iterating. Snapshotting avoids that hazard
        // without relying on the order we happen to iterate in.
        List<Enemy> snapshot = new java.util.ArrayList<>(world.getEnemies());
        for (Enemy enemy : snapshot) {
            enemy.getStatusContainer().tickAll(deltaTime, enemy, world);
        }
    }
}