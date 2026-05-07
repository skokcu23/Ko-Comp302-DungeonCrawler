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
    private final List<ShadowClone> clones; // NEW

    public GameState(Map map, Hero hero, List<Enemy> enemies, List<ShadowClone> clones) {
        this.map = map;
        this.hero = hero;
        this.enemies = enemies;
        this.clones = clones;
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

    public List<ShadowClone> getClones() {
        return clones;
    } // NEW
}