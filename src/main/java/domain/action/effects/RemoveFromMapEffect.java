package domain.action.effects;

import domain.action.ActionContext;
import domain.gameobjects.GameObject;
import domain.world.Map;
import domain.world.Targetable;

/**
 * Removes the action's target from the map at its current tile coordinates.
 *
 * Preconditions (canApply):
 * - The map exists and contains the target at its claimed tile.
 *
 * State changes (apply):
 * - Map tile at target's coordinates is cleared.
 *
 * Pairing order matters: in TAKE, AddToInventoryEffect must come before
 * RemoveFromMapEffect. If AddToInventory's precondition fails (full
 * inventory), the gate stops the chain and the item stays on the map.
 */
public class RemoveFromMapEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        Targetable target = ctx.getTarget();
        if (!(target instanceof GameObject)) {
            return false;
        }
        GameObject obj = (GameObject) target;
        Map map = ctx.getWorld().getMap();
        if (map == null) {
            return false;
        }
        GameObject atTile = map.getObject(obj.getTileX(), obj.getTileY());
        return atTile == obj;
    }

    @Override
    public void apply(ActionContext ctx) {
        GameObject target = (GameObject) ctx.getTarget();
        ctx.getWorld().removeMapObject(target.getTileX(), target.getTileY());
    }
}