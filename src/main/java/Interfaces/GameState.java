package Interfaces;

import java.util.List;

import Domain.Enemy;
import Domain.Hero;
import Domain.Map;
import Domain.ShadowClone;

public class GameState {

    private final Map map;
    private final Hero hero;
    private final List<Enemy> enemies;
    private final ShadowClone shadowClone;

    public GameState(Map map, Hero hero, List<Enemy> enemies, ShadowClone shadowClone) {
        this.map = map;
        this.hero = hero;
        this.enemies = enemies;
        this.shadowClone = shadowClone;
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

    public ShadowClone getShadowClone() {
        return shadowClone;
    }
}
