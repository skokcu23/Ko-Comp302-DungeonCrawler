package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Item;

/**
 * Removes the action's target Item from the hero's inventory.
 *
 * Used by consumable actions (EAT, DRINK, consumable READ) and DISCARD.
 *
 * Preconditions (canApply):
 * - Target is an Item.
 * - Hero exists.
 * - The target is actually present in the hero's inventory.
 *
 * State changes (apply):
 * - Item is removed from the hero's inventory.
 */
public class RemoveFromInventoryEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Item)) {
            return false;
        }
        Hero hero = ctx.getWorld().getHero();
        if (hero == null) {
            return false;
        }
        // The strongest check: the actual item is in the inventory.
        // Catches the case where the action was constructed from a stale
        // reference to an item that's already been consumed/discarded.
        return hero.getInventory().getItems().contains(ctx.getTarget());
    }

    @Override
    public void apply(ActionContext ctx) {
        Item item = (Item) ctx.getTarget();
        ctx.getWorld().getHero().removeFromInventory(item);
    }
}