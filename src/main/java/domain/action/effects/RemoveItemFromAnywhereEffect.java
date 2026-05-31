package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Item;
import domain.world.Map;

/**
 * Removes the target item from wherever it currently lives — the hero's
 * inventory, a map tile, or inside a chest. Used by consume-style
 * actions (EAT) that don't require the item to be stored first.
 *
 * This is what lets the player eat a potion directly off the ground or
 * out of a chest, with no separate TAKE step: the consume effect applies
 * the stat bonus, and this effect removes the item from its source.
 *
 * canApply: target is an Item, found in one of the three locations.
 */
public class RemoveItemFromAnywhereEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Item item))
            return false;
        return inInventory(ctx, item) || onMap(ctx, item) != null || inChest(ctx, item) != null;
    }

    @Override
    public void apply(ActionContext ctx) {
        Item item = (Item) ctx.getTarget();

        // 1. Inventory.
        if (inInventory(ctx, item)) {
            ctx.getWorld().getHero().removeFromInventory(item);
            return;
        }
        // 2. Map tile.
        int[] mapTile = onMap(ctx, item);
        if (mapTile != null) {
            ctx.getWorld().removeMapObject(mapTile[0], mapTile[1]);
            return;
        }
        // 3. Inside a chest.
        Chest chest = inChest(ctx, item);
        if (chest != null) {
            chest.getItems().remove(item);
            if (chest.getItems().isEmpty()) {
                ctx.getWorld().removeMapObject(chest.getTileX(), chest.getTileY());
            }
        }
    }

    private boolean inInventory(ActionContext ctx, Item item) {
        Hero hero = ctx.getWorld().getHero();
        return hero != null && hero.getInventory().getItems().contains(item);
    }

    /** Returns {x,y} of the item's tile if it's directly on the map, else null. */
    private int[] onMap(ActionContext ctx, Item item) {
        Map map = ctx.getWorld().getCurrentMap();
        if (map == null)
            return null;
        if (map.getObject(item.getTileX(), item.getTileY()) == item) {
            return new int[] { item.getTileX(), item.getTileY() };
        }
        return null;
    }

    /** Returns the chest containing the item, or null. */
    private Chest inChest(ActionContext ctx, Item item) {
        Map map = ctx.getWorld().getCurrentMap();
        if (map == null)
            return null;
        GameObject[][] grid = map.getGrid();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (grid[x][y] instanceof Chest chest && chest.getItems().contains(item)) {
                    return chest;
                }
            }
        }
        return null;
    }
}