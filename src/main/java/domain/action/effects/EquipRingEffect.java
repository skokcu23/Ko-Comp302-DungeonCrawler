package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.gameobjects.Ring;

/**
 * Equips a Ring onto the hero.
 *
 * Same swap model as EquipArmorEffect:
 *  - Ring stays in inventory (not consumed).
 *  - If a different ring is already equipped, its STR bonus is removed
 *    before the new one is applied.
 *  - Re-equipping the same ring is blocked.
 *
 * Preconditions (canApply):
 *  - Target is a Ring instance.
 *  - Hero exists.
 *  - Ring is in the hero's inventory.
 *  - Ring is not already the equipped ring.
 *
 * State changes (apply):
 *  - Old ring's STR bonus subtracted from hero STR (if any).
 *  - New ring's STR bonus added to hero STR.
 *  - hero.equippedRing set to the new ring.
 */
public class EquipRingEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Ring)) return false;
        Hero hero = ctx.getWorld().getHero();
        if (hero == null) return false;
        Ring target = (Ring) ctx.getTarget();
        if (!hero.getInventory().getItems().contains(target)) return false;
        if (target == hero.getEquippedRing()) return false;
        return true;
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero    = ctx.getWorld().getHero();
        Ring newRing = (Ring) ctx.getTarget();

        // Remove old ring's bonus first
        Ring old = hero.getEquippedRing();
        if (old != null) {
            hero.getStats().modifyBy(StatType.STR, -old.getStrBonus());
        }

        // Apply new ring's bonus and update the slot
        hero.getStats().modifyBy(StatType.STR, newRing.getStrBonus());
        hero.setEquippedRing(newRing);
    }
}
