package domain.action.effects;

import config.GameConfig;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.status.SpeedBoostStatus;

/**
 * Applies a temporary speed boost to the hero.
 * Used by the green potion (potion_green).
 *
 * Preconditions (canApply):
 * - Hero exists.
 * - Hero does not already have an active SpeedBoostStatus
 *   (prevents stacking multiple potions).
 *
 * State changes (apply):
 * - Adds SpeedBoostStatus to the hero's status container,
 *   which immediately increases speed and reverts it on expiry.
 */
public class SpeedBoostEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        if (hero == null)
            return false;
        return !hero.getStatusContainer().hasStatus(SpeedBoostStatus.class);
    }

    @Override
    public void apply(ActionContext ctx) {
        Hero hero = ctx.getWorld().getHero();
        SpeedBoostStatus status = new SpeedBoostStatus(
                GameConfig.SPEED_POTION_BONUS,
                GameConfig.SPEED_POTION_DURATION_SECONDS);
        status.onApply(hero);
        hero.getStatusContainer().add(status);
    }
}
