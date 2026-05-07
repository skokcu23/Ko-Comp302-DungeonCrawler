package domain.world;

import java.util.ArrayList;
import java.util.List;

import controller.MovementManager;
import domain.character.Enemy;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.Character;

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
    private final List<ShadowClone> clones = new ArrayList<>();
    private MovementManager movementManager;

    // Counters / spies for verifying mutations were called.
    int removeMapObjectCalls = 0;
    int lastRemoveX = -1;
    int lastRemoveY = -1;

    int removeEntityCalls = 0;
    Character lastRemovedEntity = null;

    int spawnEntityCalls = 0;
    public Character lastSpawnedEntity = null;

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

    public void setMovementManager(MovementManager mm) {
        this.movementManager = mm;
    }

    @Override
    public List<ShadowClone> getClones() {
        return clones;
    }

    @Override
    public void moveCharacter(Character character, double deltaTime) {
        if (movementManager != null) {
            movementManager.moveChar(character, deltaTime);
        }
    }

    // Update spawnEntity to handle ShadowClone:
    @Override
    public void spawnEntity(Character entity) {
        spawnEntityCalls++;
        lastSpawnedEntity = entity;
        if (entity instanceof Enemy) {
            enemies.add((Enemy) entity);
        } else if (entity instanceof ShadowClone) {
            ShadowClone clone = (ShadowClone) entity;
            clone.attach();
            clones.add(clone);
        }
    }

    @Override
    public void removeEntity(Character entity) {
        removeEntityCalls++;
        lastRemovedEntity = entity;
        if (entity instanceof Enemy) {
            enemies.remove(entity);
        } else if (entity instanceof ShadowClone) {
            ShadowClone clone = (ShadowClone) entity;
            clone.detach();
            clones.remove(clone);
        }
    }

    @Override
    public List<Character> getPursueTargets() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPursueTargets'");
    }

}