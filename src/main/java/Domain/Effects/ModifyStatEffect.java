package Domain.Effects;

import Domain.ActionContext;
import Domain.StatType;
import Domain.Character;
import Interfaces.Effect;

/**
 * Modifies a stat on the action's source or target by a fixed delta.
 *
 * Use cases:
 * - EAT potion: source=hero, target=HP, delta=+5
 * - Combat hit: source=hero, target=HP, delta=-damage
 * - READ scroll: source=hero, target=MANA, delta=-cost
 * - WEAR armor: source=hero, target=DEF, delta=+armorValue
 *
 * Preconditions (canApply):
 * - The selected character (per affects field) exists.
 * - For negative deltas, the character has enough of the stat to cover
 * the loss. (Prevents firing a spell with insufficient mana.)
 *
 * State changes (apply):
 * - The stat is modified by the delta. Lower-bounded by 0; no upper
 * bound enforced yet (see Stats.modifyBy).
 */
public class ModifyStatEffect implements Effect {

    /** Which character is affected. */
    public enum Affects {
        SOURCE, // the character invoking the action (usually the hero)
        TARGET // the target character (used in combat: e.g. enemy taking damage)
    }

    private final Affects affects;
    private final StatType stat;
    private final int delta;

    public ModifyStatEffect(Affects affects, StatType stat, int delta) {
        this.affects = affects;
        this.stat = stat;
        this.delta = delta;
    }

    @Override
    public boolean canApply(ActionContext ctx) {
        Character character = pickCharacter(ctx);
        if (character == null) {
            return false;
        }
        // For negative deltas (consumption: mana cost, energy cost,
        // damage), require the character to have enough of the stat.
        // For positive deltas (healing, buffs), there's no precondition
        // beyond the character existing.
        if (delta < 0) {
            return character.getStats().get(stat) >= -delta;
        }
        return true;
    }

    @Override
    public void apply(ActionContext ctx) {
        Character character = pickCharacter(ctx);
        character.getStats().modifyBy(stat, delta);
    }

    /**
     * Resolves which character this effect applies to.
     * Returns null if the selector points to something that isn't a character.
     */
    private Character pickCharacter(ActionContext ctx) {
        switch (affects) {
            case SOURCE:
                return ctx.getSource();
            case TARGET:
                // Now that target is Targetable, this check compiles cleanly.
                if (ctx.getTarget() instanceof Character) {
                    return (Character) ctx.getTarget();
                }
                return null;
            default:
                return null;
        }
    }
}