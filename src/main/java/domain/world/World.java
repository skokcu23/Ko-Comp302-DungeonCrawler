package domain.world;

import java.util.List;

import domain.character.Character;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;

/**
 * The mutable game world that statuses and effects act upon.
 * Read-only views are accessed through getters; mutations go through the
 * named methods below so all changes funnel through a single, observable
 * surface.
 */
public interface World {

    // === Read access ===

    Map getMap();

    Hero getHero();

    List<Enemy> getEnemies();

    // === Mutations ===

    /**
     * Schedules removal of an entity (hero or enemy) from the world.
     * Removal may be deferred until the current tick phase completes,
     * so callers should not assume the entity is gone immediately.
     */
    void removeEntity(Character entity);

    /**
     * Adds a newly created entity to the world. The entity must already
     * have its position set.
     */
    void spawnEntity(Character entity);

    /**
     * Removes the GameObject at the given tile coordinates from the map.
     * No-op if the tile is empty or out of bounds.
     */
    void removeMapObject(int tileX, int tileY);

    /**
     * Integrates a character's velocity into its position for one frame,
     * applying collision detection against the map. The character's
     * velocity components may be zeroed if collision blocks motion on
     * that axis.
     *
     * Used by motion observers (the shadow clone) and by AI tick systems
     * to advance their entities through the world.
     */
    void moveCharacter(Character character, double deltaTime);

    /**
     * Active shadow clones in the world. Clones are subscribed observers
     * of the hero's motion and have their own status containers.
     */
    List<ShadowClone> getClones();

    List<Character> getPursueTargets();

    List<Hitbox> getHitboxes();

    void spawnHitbox(Hitbox hitbox);

    /**
     * Returns all characters in the world (hero, enemies, clones).
     * Used by the collision system to test hitbox impacts against every
     * possible target.
     */
    List<Character> getAllCharacters();

    Map getCurrentMap();
}