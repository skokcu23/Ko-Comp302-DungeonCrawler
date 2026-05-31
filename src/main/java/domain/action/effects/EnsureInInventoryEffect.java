package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Item;
import domain.gameobjects.Inventory;
import domain.world.Map;

/**
 * Ensures the target item is in the hero's inventory before a
 * subsequent equip effect runs. This is what lets the player equip a
 * weapon/armor/ring directly from the ground or a chest: the item is
 * pulled into the inventory first, then the equip effect points the
 * equipment slot at it.
 *
 * Behavior:
 * - Item already in inventory: no-op (already where it needs to be).
 * - Item on the ground or in a chest: removed from there, added to
 * inventory. If a chest empties as a result, the chest is removed.
 *
 * canApply: target is an Item, and EITHER it's already in the inventory
 * OR there's room to add it (so equip-from-ground respects the
 * inventory cap, same as TAKE).
 */
public class EnsureInInventoryEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Item item))
            return false;
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;

        Inventory inv = hero.getInventory();
        if (inv.getItems().contains(item))
            return true; // already in inventory
        return !inv.isFull(); // room to bring it in
    }

    @Override
    public void apply(ActionContext ctx) {
        Item item = (Item) ctx.getTarget();
        Hero hero = ctx.getWorld().getHero();
        Inventory inv = hero.getInventory();

        if (inv.getItems().contains(item))
            return; // already there

        // Remove from wherever it currently lives, then add to inventory.
        removeFromSource(ctx, item);
        inv.addItem(item);
    }

    private void removeFromSource(ActionContext ctx, Item item) {
        Map map = ctx.getWorld().getCurrentMap();
        if (map == null)
            return;

        // Map tile.
        if (map.getObject(item.getTileX(), item.getTileY()) == item) {
            ctx.getWorld().removeMapObject(item.getTileX(), item.getTileY());
            return;
        }
        // Chest.
        GameObject[][] grid = map.getGrid();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (grid[x][y] instanceof Chest chest && chest.getItems().contains(item)) {
                    chest.getItems().remove(item);
                    if (chest.getItems().isEmpty()) {
                        ctx.getWorld().removeMapObject(chest.getTileX(), chest.getTileY());
                    }
                    return;
                }
            }
        }
    }
}