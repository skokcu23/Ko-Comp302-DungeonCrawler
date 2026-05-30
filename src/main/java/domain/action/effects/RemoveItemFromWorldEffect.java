package domain.action.effects;

import domain.action.ActionContext;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.gameobjects.Item;
import domain.world.Map;
import domain.world.World;

/**
 * Removes an item from wherever it currently lives in the world. The
 * item may be on the map directly (lying on a tile) or inside a chest's
 * internal item list. The effect figures out which.
 *
 * When an item is removed from a chest and that chest becomes empty as
 * a result, the chest is also removed from the map. This keeps the
 * world tidy without requiring a separate "consume empty container"
 * action.
 *
 * canApply: target is an Item, and the item is reachable either on the
 * map's grid OR inside some chest on the map.
 */
public class RemoveItemFromWorldEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Item))
            return false;
        return findLocation(ctx) != null;
    }

    @Override
    public void apply(ActionContext ctx) {
        Item item = (Item) ctx.getTarget();
        Location loc = findLocation(ctx);
        if (loc == null)
            return; // canApply check should have caught this
        loc.remove(ctx.getWorld());
    }

    /**
     * Walks the map looking for where the item currently lives. Returns
     * a Location describing the removal action, or null if the item
     * can't be found.
     */
    private Location findLocation(ActionContext ctx) {
        Item item = (Item) ctx.getTarget();
        Map map = ctx.getWorld().getCurrentMap();
        if (map == null)
            return null;

        // 1. Direct hit: item is on the map at its own tile.
        GameObject tileObj = map.getObject(item.getTileX(), item.getTileY());
        if (tileObj == item) {
            return new MapTileLocation(item.getTileX(), item.getTileY());
        }

        // 2. Item is inside a chest somewhere on the map.
        GameObject[][] grid = map.getGrid();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (grid[x][y] instanceof Chest chest
                        && chest.getItems().contains(item)) {
                    return new ChestLocation(chest, item);
                }
            }
        }
        return null;
    }

    /** Where an item lives — knows how to remove itself from the world. */
    private interface Location {
        void remove(World world);
    }

    private record MapTileLocation(int x, int y) implements Location {
        @Override
        public void remove(World world) {
            world.removeMapObject(x, y);
        }
    }

    private record ChestLocation(Chest chest, Item item) implements Location {
        @Override
        public void remove(World world) {
            chest.getItems().remove(item);
            if (chest.getItems().isEmpty()) {
                world.removeMapObject(chest.getTileX(), chest.getTileY());
            }
        }
    }
}