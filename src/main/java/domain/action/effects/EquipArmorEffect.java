package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.gameobjects.Armor;

/**
 * Equips an Armor piece onto the hero.
 *
 * Behaviour mirrors EquipWeaponEffect:
 * - Armor stays in inventory (not consumed).
 * - If a different armor is already equipped, its DEF bonus is removed
 * before the new one is applied — so the hero never stacks bonuses
 * from swapping.
 * - Re-equipping the same piece is blocked (canApply returns false).
 *
 * Preconditions (canApply):
 * - Target is an Armor instance.
 * - Hero exists.
 * - Armor is in the hero's inventory.
 * - Armor is not already the equipped armor.
 *
 * State changes (apply):
 * - Old armor's DEF bonus subtracted from hero DEF (if any).
 * - New armor's DEF bonus added to hero DEF.
 * - hero.equippedArmor set to the new armor.
 */
public class EquipArmorEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Armor target))
            return false;
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;
        if (target == hero.getEquippedArmor())
            return false; // already equipped

        boolean inInventory = hero.getInventory().getItems().contains(target);
        return inInventory || !hero.getInventory().isFull();
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        Armor newArmor = (Armor) ctx.getTarget();

        // Remove old armor's bonus first
        Armor old = hero.getEquippedArmor();
        if (old != null) {
            hero.getStats().modifyBy(StatType.DEF, -old.getDefBonus());
        }

        // Apply new armor's bonus and update the slot
        hero.getStats().modifyBy(StatType.DEF, newArmor.getDefBonus());
        hero.setEquippedArmor(newArmor);
    }
}
