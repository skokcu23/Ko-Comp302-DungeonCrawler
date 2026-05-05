package Interfaces;

import java.util.List;

import Domain.Character;
import Domain.Enemy;
import Domain.Hero;
import Domain.Map;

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
}