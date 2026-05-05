package Domain;

import java.util.ArrayList;
import java.util.List;

import Interfaces.World;

/**
 * Test double for World. Provides deterministic, observable behavior for
 * effect tests without needing a full PlayManager.
 *
 * Used only in tests — the production World is PlayManager.
 */
public class FakeWorld implements World {

    private Map map;
    private Hero hero;
    private final List<Enemy> enemies = new ArrayList<>();

    // Counters / spies for verifying mutations were called.
    int removeMapObjectCalls = 0;
    int lastRemoveX = -1;
    int lastRemoveY = -1;

    int removeEntityCalls = 0;
    Character lastRemovedEntity = null;

    int spawnEntityCalls = 0;
    Character lastSpawnedEntity = null;

    @Override
    public Map getMap() {
        return map;
    }

    @Override
    public Hero getHero() {
        return hero;
    }

    @Override
    public List<Enemy> getEnemies() {
        return enemies;
    }

    @Override
    public void removeEntity(Character entity) {
        removeEntityCalls++;
        lastRemovedEntity = entity;
        if (entity instanceof Enemy) {
            enemies.remove(entity);
        }
    }

    @Override
    public void spawnEntity(Character entity) {
        spawnEntityCalls++;
        lastSpawnedEntity = entity;
        if (entity instanceof Enemy) {
            enemies.add((Enemy) entity);
        }
    }

    @Override
    public void removeMapObject(int tileX, int tileY) {
        removeMapObjectCalls++;
        lastRemoveX = tileX;
        lastRemoveY = tileY;
        if (map != null) {
            map.removeObject(tileX, tileY);
        }
    }

    // === Test helpers ===

    public void setMap(Map map) {
        this.map = map;
    }

    public void setHero(Hero hero) {
        this.hero = hero;
    }
}