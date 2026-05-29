package domain.character.enemy.ai;
import java.util.Random;
import config.GameConfig;
import domain.character.Character;
import domain.character.enemy.Enemy;
import domain.combat.Hitbox;
import domain.combat.motion.LinearMotion;
import domain.combat.policy.SingleHitPolicy;
import domain.combat.shape.CircleShape;
import domain.world.World;

import java.util.List;

/**
 * Sorcerer behavior per spec (page 7-8):
 * - Has magical abilities, no physical movement (only teleports)
 * - Every 5 seconds, fires a ranged magical projectile toward the
 * hero (or nearest pursue target). The projectile travels in a
 * straight line and is blocked by walls/columns.
 * - Every 7 seconds, with 50% probability, teleports to a random
 * empty tile on the map.
 * - Can see the hero even without line of sight (no vision range
 * limit, unlike Knight).
 *
 * Currently a skeleton: the timers, projectile spawn, and teleport
 * logic are not implemented. The structure below documents the
 * intended flow.
 *
 * Implementation depends on:
 * - A Projectile entity type and World.spawnProjectile (combat work)
 * - A teleport mechanism (Map helper to find a random empty tile)
 */
public class SorcererStrategy implements AIStrategy {

    // Timers tick down each frame. When zero or below, the corresponding
    // action fires and the timer resets.
    private double projectileCooldown = 5.0;
    private double teleportCooldown = 7.0;
    private long lastUpdateTime = System.nanoTime();
    @Override
    public void updateAI(Enemy self, World world) {
        // Sorcerer doesn't walk, so we always zero linear velocity.
        // (Teleport is handled separately as a position warp.)
        self.setVx(0);
        self.setVy(0);

        // TODO(combat): tick projectileCooldown using deltaTime once it's
        // threaded through. Currently strategies don't receive deltaTime
        // because the existing KnightMeleeStrategy doesn't need it.
        // When combat lands, the AIStrategy interface will likely gain a
        // deltaTime parameter — at which point sorcerer's timers tick
        // and tryFireProjectile / tryTeleport are invoked when ready.
        


        long now = System.nanoTime();
        double deltaTime = (now - lastUpdateTime) / 1_000_000_000.0;
        lastUpdateTime = now;
        projectileCooldown -= deltaTime;
        
        teleportCooldown -= deltaTime;
        if (projectileCooldown <= 0) {
            tryFireProjectile(self, world);
            projectileCooldown = GameConfig.SORCERER_PROJECTILE_INTERVAL_SECONDS;
        }
        if (teleportCooldown <= 0 && pickNearestTarget(self, world) == null) {
            
                tryTeleport(self, world);
            
            teleportCooldown = GameConfig.SORCERER_TELEPORT_INTERVAL_SECONDS;
        }
    }

    /**
     * Fires a magical projectile toward the nearest pursue target if the
     * sorcerer's projectile cooldown has elapsed.
     *
     * TODO(combat): implement once Projectile entity and World.spawnProjectile
     * exist. Sorcerer can see all pursue targets regardless of distance
     * (no vision range filter), unlike Knight.
     */
    private void tryFireProjectile(Enemy self, World world) {
        Character target = pickNearestTarget(self, world);
        if (target == null)
            return;

        double angle = Math.atan2(target.getY() - self.getY(), target.getX() - self.getX());
        double speed = 220.0; // pixels per second
        double rangePixels = GameConfig.SORCERER_ATTACK_RANGE * GameConfig.TILE_SIZE;
        double lifetimeSec = rangePixels / speed;

        Hitbox bolt = new Hitbox(
                self,
                GameConfig.SORCERER_PROJECTILE_DAMAGE,
                new CircleShape(GameConfig.PROJECTILE_HIT_RADIUS),
                new LinearMotion(angle, speed),
                new SingleHitPolicy(),
                "projectile:sorcerer",
                self.getX(), self.getY(),
                angle,
                lifetimeSec);
        world.spawnHitbox(bolt);
    }

    /**
     * Teleports the sorcerer to a random empty tile if the teleport
     * cooldown has elapsed and a 50% roll succeeds.
     */
    @SuppressWarnings("unused")
    private void tryTeleport(Enemy self, World world) {
        // Implementation outline:
        // 1. If teleportCooldown > 0, return.
        // 2. teleportCooldown = 7.0 regardless of roll outcome.
        // 3. If random < 0.5, pick a random empty tile from the map
        // and self.placeAtTile(x, y).
        List<int[]> emptyTiles = world.getMap().getEmptyTiles();
        if (emptyTiles.isEmpty()) return;
        
        int[] tile = emptyTiles.get(getRandom(emptyTiles.size()));
        self.placeAtTile(tile[0], tile[1]);
       

    }
    private int getRandom(int l){
        Random rand = new Random();
        return rand.nextInt(l);

        

    }

    /**
     * Sorcerer's target selection: nearest pursue target, no vision
     * range limit (sees through walls per spec).
     *
     * Differs from KnightMeleeStrategy.pickTarget by skipping the
     * KNIGHT_VISION_RANGE filter.
     */


    private Character pickNearestTarget(Enemy self, World world) {
        Character best = null;
        double bestDist = Double.MAX_VALUE;
        for (Character c : world.getPursueTargets()) {
            int dx = Math.abs(self.getTileX() - c.getTileX());
            int dy = Math.abs(self.getTileY() - c.getTileY());
            int distance = Math.max(dx, dy);
            if (distance <= GameConfig.SORCERER_ATTACK_RANGE && distance < bestDist) {
                best = c;
                bestDist = distance;
            }
        }
        return best;
    }
}