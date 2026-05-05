package Domain.Effects;

import Domain.ActionContext;
import Domain.Hero;
import Domain.Item;
import Interfaces.Effect;
import Interfaces.World;

/**
 * Adds the action's target Item to the hero's inventory.
 *
 * Preconditions (canApply):
 * - Target is an Item (not a wall, not a static object).
 * - Hero exists in the world.
 * - Hero's inventory has at least one free slot.
 *
 * State changes (apply):
 * - Item is appended to the hero's inventory.
 *
 * This effect does NOT remove the item from the map. Pair it with
 * RemoveFromMapEffect to express "TAKE" as a complete action.
 */
public class AddToInventoryEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        // Target must be an Item — you can't put a wall in your pocket.
        if (!(ctx.getTarget() instanceof Item)) {
            return false;
        }
        // Hero must exist. In practice it always will during normal play,
        // but we don't assume.
        Hero hero = ctx.getWorld().getHero();
        if (hero == null) {
            return false;
        }
        // The actual capacity check.
        return !hero.getInventory().isFull();
    }

    @Override
    public void apply(ActionContext ctx) {
        // By contract, canApply has already returned true, so all of these
        // casts and accesses are safe. We do not re-check; doing so would
        // both duplicate the precondition logic and mask contract violations.
        Item item = (Item) ctx.getTarget();
        Hero hero = ctx.getWorld().getHero();
        hero.getInventory().addItem(item);
    }
}