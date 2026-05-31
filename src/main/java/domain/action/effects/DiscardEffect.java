package domain.action.effects;

import config.GameConfig;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.gameobjects.Armor;
import domain.gameobjects.Item;
import domain.gameobjects.Ring;
import domain.gameobjects.Weapon;

/**
 * DISCARD — permanently removes an inventory item. Per spec, discarded
 * items are irretrievably lost (they are NOT dropped back on the map).
 *
 * If the discarded item is currently equipped (weapon, armor, or ring),
 * its stat bonus is reverted and the equip slot cleared first — so the
 * hero doesn't keep a buff from an item they no longer own. This is the
 * single place that guarantees discard-while-equipped stays consistent;
 * Hero.removeFromInventory clears the slot pointer but does NOT revert
 * the bonus, so doing the revert here is essential.
 *
 * canApply: target is an Item present in the hero's inventory.
 */
public class DiscardEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Item item))
            return false;
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;
        return hero.getInventory().getItems().contains(item);
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        Item item = (Item) ctx.getTarget();

        revertEquipBonusIfEquipped(hero, item);
        hero.removeFromInventory(item);
    }

    /**
     * If the item is the currently-equipped weapon/armor/ring, undo its
     * stat contribution and clear the slot before removal. No-op for
     * items that aren't equipped.
     */
    private void revertEquipBonusIfEquipped(Hero hero, Item item) {
        if (item instanceof Weapon w && w == hero.getEquippedWeapon()) {
            hero.getStats().modifyBy(StatType.STR, -w.getAtk());
            hero.setEquippedWeapon(null);
        } else if (item instanceof Armor a && a == hero.getEquippedArmor()) {
            hero.getStats().modifyBy(StatType.DEF, -a.getDefBonus());
            hero.setEquippedArmor(null);
        } else if (item instanceof Ring r && r == hero.getEquippedRing()) {
            hero.getStats().modifyBy(StatType.STR, -r.getStrBonus());
            hero.setEquippedRing(null);
        }
    }
}