package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.gameobjects.Item;
import domain.gameobjects.Weapon;

/**
 * Marks the target Item as the hero's currently equipped weapon.
 *
 * Per spec (page 8): "at any time hero can carry multiple weapons but only
 * one of them can be equipped. Equipped weapon keeps occupying space on
 * the inventory. Equipping another weapon automatically unequips the
 * current one."
 *
 * The equipped weapon is referenced by Hero.equippedWeapon but remains
 * physically present in the inventory list — the field is a pointer
 * into the inventory, not a separate storage slot. Equipping a new
 * weapon simply overwrites the pointer; the old weapon stays in
 * inventory, the new one stays in inventory, only the active reference
 * changes.
 *
 * Preconditions (canApply):
 * - Target is an Item.
 * - Hero exists.
 * - The item is in the hero's inventory (you must pick a weapon up
 * before equipping it).
 * - The item is not already equipped (avoids no-op clutter in the
 * menu — re-equipping an already-equipped weapon does nothing).
 *
 * State changes (apply):
 * - Hero.equippedWeapon is set to the target.
 */
public class EquipWeaponEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Weapon target))
            return false;
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;
        if (target == hero.getEquippedWeapon())
            return false; // already equipped

        // Accept if it's in inventory OR can be brought in (equip-from-ground).
        boolean inInventory = hero.getInventory().getItems().contains(target);
        return inInventory || !hero.getInventory().isFull();
    }

    @Override
    public void apply(ActionContext ctx) {
        Weapon weapon = (Weapon) ctx.getTarget();
        ctx.getWorld().getHero().setEquippedWeapon(weapon);
        ctx.getSource().getStats().modifyBy(StatType.STR, weapon.getAtk());
    }
}