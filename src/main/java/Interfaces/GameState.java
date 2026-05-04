package Interfaces;

import java.util.List;

import Domain.Enemy;
import Domain.Hero;
import Domain.Map;

public class GameState {

    private final Map map;
    private final Hero hero;
    private final List<Enemy> enemies;

    public GameState(Map map, Hero hero, List<Enemy> enemies) {
        this.map = map;
        this.hero = hero;
        this.enemies = enemies;
    }

    public Map getMap() {
        return map;
    }

    public Hero getHero() {
        return hero;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }
}