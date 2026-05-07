package controller;

import java.util.List;

import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.world.World;

/**
 * Ticks every Character's status container once per frame.
 * This is the only place where statuses get ticked; nothing else should
 * call StatusContainer.tickAll directly.
 */
public class StatusTickSystem {

    public void update(double deltaTime, World world) {
        // Hero
        if (world.getHero() != null) {
            world.getHero().getStatusContainer()
                    .tickAll(deltaTime, world.getHero(), world);
        }

        // Enemies — snapshot to avoid CME if a status removes its owner.
        List<Enemy> enemySnapshot = new java.util.ArrayList<>(world.getEnemies());
        for (Enemy enemy : enemySnapshot) {
            enemy.getStatusContainer().tickAll(deltaTime, enemy, world);
        }

        // Clones — same snapshot pattern. When LifetimeStatus expires
        // it calls world.removeEntity which mutates the live clones list.
        List<ShadowClone> cloneSnapshot = new java.util.ArrayList<>(world.getClones());
        for (ShadowClone clone : cloneSnapshot) {
            clone.getStatusContainer().tickAll(deltaTime, clone, world);
        }
    }
}