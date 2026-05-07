package domain.character.enemy.ai;

import domain.character.enemy.Enemy;
import domain.world.World;

/**
 * Encapsulates an enemy's per-tick behavior. Strategies are stateless
 * (or hold only short-lived per-frame state) and shared across enemies
 * of the same type — a single KnightMeleeStrategy instance can drive
 * every knight on the floor.
 *
 * Different strategies represent different AI "modes":
 * - KnightMeleeStrategy: pursue and melee in standard mode
 * - WeaponSeekingStrategy: walk to nearest weapon, then switch to
 * KnightMeleeStrategy (Team Match)
 * - SorcererStrategy: teleport and fire projectiles (when combat arrives)
 *
 * Switching strategies on the fly (e.g., a knight that picks up a weapon
 * and changes from seeking to melee) is supported via Enemy.setAIStrategy.
 */
public interface AIStrategy {

    /**
     * Called every game tick. The strategy reads the enemy's state and
     * the world, and updates the enemy's velocity, status, or any other
     * per-tick decisions.
     */
    void updateAI(Enemy self, World world);
}