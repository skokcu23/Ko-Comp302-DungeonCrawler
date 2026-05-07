package domain.action.effects;

import domain.action.ActionContext;
import domain.character.StatType;
import domain.character.Stats;
import domain.character.Character;
import domain.gameobjects.Item;

/**
 * Reads stat bonuses from the target Item's stats and applies them to the
 * source character. Unlike ModifyStatEffect, the delta is not fixed at
 * construction time — it's read from the item, so different instances of
 * the same item type can have different effects (e.g. small potion +5 HP
 * vs. large potion +15 HP).
 *
 * Applies all non-zero stats on the item: hp, mana, str, def, energy.
 * This means a hypothetical "elixir" with hp+5 AND mana+5 set on its
 * stats would replenish both with one effect. Items that should only
 * affect one stat must have only that stat set on their Stats.
 *
 * Preconditions (canApply):
 * - Target is an Item.
 * - Source character exists.
 * - Target has a Stats object attached (not null).
 *
 * State changes (apply):
 * - Each non-zero stat on the item is added to the source's matching stat.
 */
public class ConsumeStatBonusEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Item)) {
            return false;
        }
        Item item = (Item) ctx.getTarget();
        if (item.getStats() == null) {
            return false;
        }
        return ctx.getSource() != null;
    }

    @Override
    public void apply(ActionContext ctx) {
        Item item = (Item) ctx.getTarget();
        Stats bonus = item.getStats();
        Stats target = ctx.getSource().getStats();

        // Apply each non-zero stat. Zero values mean "don't change this stat."
        // We use modifyBy so values clamp to >= 0 (for negative bonuses,
        // which a hypothetical poisoned food might have).
        if (bonus.getHp() != 0)
            target.modifyBy(StatType.HP, bonus.getHp());
        if (bonus.getMana() != 0)
            target.modifyBy(StatType.MANA, bonus.getMana());
        if (bonus.getStr() != 0)
            target.modifyBy(StatType.STR, bonus.getStr());
        if (bonus.getDef() != 0)
            target.modifyBy(StatType.DEF, bonus.getDef());
        if (bonus.getEnergy() != 0)
            target.modifyBy(StatType.ENERGY, bonus.getEnergy());

    }
}