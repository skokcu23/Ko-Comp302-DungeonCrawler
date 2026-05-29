package domain.world;

import java.util.ArrayList;
import java.util.List;

import controller.MovementManager;
import domain.character.Character;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;
import domain.gameobjects.GameObject;

/**
 * Test double for World. Implements every method on the World interface
 * with simple in-memory storage. Optionally delegates motion to a real
 * MovementManager if one is wired in via setMovementManager — this lets
 * tests that involve collision use the real movement code rather than
 * reimplementing it in the fake.
 *
 * Lives in test/ — production code never imports this.
 *
 * Conventions:
 * - spawnEntity/removeEntity branch by subtype the same way
 * PlayManager does, so tests exercise the real lifecycle (clone
 * attach/detach in particular).
 * - The exposed lists are the real backing collections; tests can
 * mutate them directly when convenient, but the spawn/remove
 * methods are preferred so lifecycle hooks fire.
 * - Helpers prefixed with "fake_" exist purely for test convenience
 * (e.g., fake_lastSpawnedHitbox) and are not part of the World
 * interface.
 */
public class FakeWorld implements World {

    private Map map;
    private Hero hero;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<ShadowClone> clones = new ArrayList<>();
    private final List<Hitbox> hitboxes = new ArrayList<>();

    private MovementManager movementManager;

    // === Test-facing observation hooks ===
    public int spawnEntityCalls = 0;
    public int removeEntityCalls = 0;
    public Character lastSpawnedEntity;
    public Character lastRemovedEntity;
    public Hitbox lastSpawnedHitbox;

    // ===========================================================
    // Test setup helpers (not part of the World interface)
    // ===========================================================

    public void setMap(Map map) {
        this.map = map;
        if (movementManager != null)
            movementManager.setMap(map);
    }

    public void setHero(Hero hero) {
        this.hero = hero;
    }

    /**
     * If set, moveCharacter delegates to the real MovementManager so
     * collision detection actually runs in tests. If null, moveCharacter
     * is a no-op (use this for tests that don't care about movement).
     */
    public void setMovementManager(MovementManager mm) {
        this.movementManager = mm;
        if (mm != null && map != null)
            mm.setMap(map);
    }

    public void clear() {
        enemies.clear();
        clones.clear();
        hitboxes.clear();
        hero = null;
        spawnEntityCalls = 0;
        removeEntityCalls = 0;
        lastSpawnedEntity = null;
        lastRemovedEntity = null;
        lastSpawnedHitbox = null;
    }

    // ===========================================================
    // World interface — read methods
    // ===========================================================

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
    public List<ShadowClone> getClones() {
        return clones;
    }

    /**
     * Convenience aggregation for tests written against the
     * (possibly future) unified NPC list. Not strictly required by
     * the World interface in current code, but useful and harmless.
     */
    public List<Character> getNPCs() {
        List<Character> npcs = new ArrayList<>();
        npcs.addAll(enemies);
        npcs.addAll(clones);
        return npcs;
    }

    @Override
    public List<Character> getAllCharacters() {
        List<Character> all = new ArrayList<>();
        if (hero != null)
            all.add(hero);
        all.addAll(enemies);
        all.addAll(clones);
        return all;
    }

    @Override
    public List<Character> getPursueTargets() {
        List<Character> targets = new ArrayList<>();
        if (hero != null)
            targets.add(hero);
        targets.addAll(clones);
        return targets;
    }

    @Override
    public List<Hitbox> getHitboxes() {
        return hitboxes;
    }

    // ===========================================================
    // World interface — mutation methods
    // ===========================================================

    @Override
    public void spawnEntity(Character entity) {
        spawnEntityCalls++;
        lastSpawnedEntity = entity;
        if (entity instanceof Enemy e) {
            enemies.add(e);
        } else if (entity instanceof ShadowClone c) {
            c.attach();
            clones.add(c);
        }
        // Hero is set via setHero, not spawnEntity.
    }

    @Override
    public void removeEntity(Character entity) {
        removeEntityCalls++;
        lastRemovedEntity = entity;
        if (entity instanceof Enemy e) {
            enemies.remove(e);
        } else if (entity instanceof ShadowClone c) {
            c.detach();
            clones.remove(c);
        }
        // Hero death is deliberately a no-op here, mirroring
        // PlayManager.removeEntity — game-over handling lives in
        // the game loop.
    }

    @Override
    public void spawnHitbox(Hitbox hitbox) {
        lastSpawnedHitbox = hitbox;
        hitboxes.add(hitbox);
    }

    @Override
    public void removeMapObject(int tileX, int tileY) {
        if (map != null)
            map.removeObject(tileX, tileY);
    }

    @Override
    public void moveCharacter(Character character, double deltaTime) {
        if (movementManager != null) {
            movementManager.moveChar(character, deltaTime);
        }
        // Else: no-op. Tests that don't care about real motion can
        // skip wiring a MovementManager.
    }
}