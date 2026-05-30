package domain.action.effects;

import config.GameConfig;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.ShadowClone;
import domain.status.LifetimeStatus;
import domain.world.Map;

/**
 * Spawns a ShadowClone next to the hero, lasting 7 seconds.
 *
 * Preconditions (canApply):
 * - Hero exists.
 * - There's at least one walkable, empty tile adjacent to the hero
 * for the clone to spawn on.
 *
 * State changes (apply):
 * - A new ShadowClone is constructed at a free adjacent tile.
 * - A LifetimeStatus(7s) is attached to it.
 * - The clone is added to the world (which subscribes it to the hero).
 */
public class SpawnCloneEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        if (hero == null) {
            return false;
        }
        if (hero.getStats().getEnergy() <= GameConfig.SHADOW_SCROLL_USE_COST) {
            return false;
        }
        return findSpawnTile(ctx) != null;
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        int[] spawn = findSpawnTile(ctx);
        // canApply guarantees spawn != null — if it's null here, the
        // contract was violated by the caller.

        ShadowClone clone = new ShadowClone(hero, ctx.getWorld());
        clone.placeAtTile(spawn[0], spawn[1]);
        clone.getStatusContainer().add(new LifetimeStatus(GameConfig.SHADOW_CLONE_LIFETIME_SECONDS));

        ctx.getWorld().spawnEntity(clone);
    }

    /**
     * Finds an empty walkable tile in the 8 cells adjacent to the hero.
     * Returns null if the hero is fully surrounded by walls or objects.
     */
    private int[] findSpawnTile(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        Map map = ctx.getWorld().getMap();
        if (map == null) {
            return null;
        }

        int hx = hero.getTileX();
        int hy = hero.getTileY();

        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                int tx = hx + dx;
                int ty = hy + dy;
                if (map.isWalkable(tx, ty) && map.getObject(tx, ty) == null) {
                    return new int[] { tx, ty };
                }
            }
        }
        return null;
    }
}