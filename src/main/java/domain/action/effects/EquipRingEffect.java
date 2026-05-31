package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.gameobjects.Ring;

/**
 * Equips a ring on the hero, granting its STR bonus immediately. If
 * the hero already has a ring equipped, that ring is unequipped first
 * (its bonus reverted) and the new one's bonus is applied. The result
 * is exactly one equipped ring at any time.
 *
 * Both rings remain in inventory regardless of equip state — the
 * "equipped" status is just a pointer on the hero. The same pattern
 * the weapon equip uses.
 *
 * Preconditions:
 * - Target is a Ring.
 * - Ring is in the hero's inventory.
 * - Ring is not already the equipped ring (re-equipping the same
 * ring is a no-op, no point showing the action).
 *
 * State changes:
 * - If a different ring is currently equipped, revert its STR bonus.
 * - Apply the new ring's STR bonus to the hero.
 * - Set hero.equippedRing to the new ring.
 */
public class EquipRingEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Ring target))
            return false;
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;
        if (target == hero.getEquippedRing())
            return false; // already equipped

        boolean inInventory = hero.getInventory().getItems().contains(target);
        return inInventory || !hero.getInventory().isFull();
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        Ring newRing = (Ring) ctx.getTarget();

        // Revert the currently-equipped ring's bonuses, if any.
        Ring oldRing = hero.getEquippedRing();
        if (oldRing != null) {
            hero.getStats().modifyBy(StatType.STR, -oldRing.getStrBonus());
            hero.getStats().modifyBy(StatType.DEF, -oldRing.getDefBonus());
        }

        // Apply the new ring's bonuses and update the equipped pointer.
        hero.getStats().modifyBy(StatType.STR, newRing.getStrBonus());
        hero.getStats().modifyBy(StatType.DEF, newRing.getDefBonus());
        hero.setEquippedRing(newRing);
    }
}