package Controller;

import java.util.List;
import Domain.Enemy;
import Domain.Hero;

public class EnemyUpdateManager {

    private List<Enemy> enemies;
    MovementManager movementManager;
    Hero hero;

    public EnemyUpdateManager(List<Enemy> enemies, MovementManager movementManager, Hero hero) {
        this.enemies = enemies;
        this.movementManager = movementManager;
        this.hero = hero;
    }

    public void update(double deltaTime) {
        for (Enemy enemy : enemies) {
            enemy.updateAI(hero);
            movementManager.moveChar(enemy, deltaTime);
        }
    }

}
