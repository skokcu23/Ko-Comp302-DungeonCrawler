package domain.world;

import java.util.List;

import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;

public class GameState {

    private final Map map;
    private final Hero hero;
    private final List<Enemy> enemies;
    private final List<ShadowClone> clones;
    private final List<Hitbox> hitboxes; // NEW

    public GameState(Map map, Hero hero,
            List<Enemy> enemies,
            List<ShadowClone> clones,
            List<Hitbox> hitboxes) {
        this.map = map;
        this.hero = hero;
        this.enemies = enemies;
        this.clones = clones;
        this.hitboxes = hitboxes;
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
    }

    public List<Hitbox> getHitboxes() {
        return hitboxes;
    } // NEW
}