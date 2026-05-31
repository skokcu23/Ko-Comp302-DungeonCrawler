package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.character.StatType;
import domain.gameobjects.Armor;
import domain.gameobjects.Ring;
import domain.gameobjects.Weapon;

/**
 * Removes an equipped item from its slot and reverses any stat bonuses.
 * Works for weapon, armor, and ring — checks which slot the target occupies.
 */
public class UnequipEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;
        Object target = ctx.getTarget();
        if (target instanceof Weapon w)
            return w == hero.getEquippedWeapon();
        if (target instanceof Armor a)
            return a == hero.getEquippedArmor();
        if (target instanceof Ring r)
            return r == hero.getEquippedRing();
        return false;
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        Object target = ctx.getTarget();

        if (target instanceof Weapon w && w == hero.getEquippedWeapon()) {
            hero.getStats().modifyBy(StatType.STR, -w.getAtk());
            hero.setEquippedWeapon(null);
        } else if (target instanceof Armor a && a == hero.getEquippedArmor()) {
            hero.getStats().modifyBy(StatType.DEF, -a.getDefBonus());
            hero.setEquippedArmor(null);
        } else if (target instanceof Ring r && r == hero.getEquippedRing()) {
            hero.getStats().modifyBy(StatType.STR, -r.getStrBonus());
            hero.getStats().modifyBy(StatType.DEF, -r.getDefBonus());
            hero.setEquippedRing(null);
        }
    }
}
