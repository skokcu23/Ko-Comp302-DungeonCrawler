package controller;

import java.util.List;

import domain.character.enemy.Enemy;
import domain.world.World;

public class EnemyUpdateManager {

    private List<Enemy> enemies;
    MovementManager movementManager;
    private World world;

    public EnemyUpdateManager(List<Enemy> enemies, MovementManager movementManager, World world) {
        this.enemies = enemies;
        this.movementManager = movementManager;
        this.world = world;
    }

    public void update(double deltaTime) {
        for (Enemy enemy : enemies) {
            enemy.updateAI(world);
            movementManager.moveChar(enemy, deltaTime);
        }
    }

}
