package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.Key;

/**
 * The "open" action's effect. Handles both locked and unlocked chests:
 *
 * - Unlocked chest: marks it open.
 * - Locked chest, hero has a matching key: consumes the key, marks
 * the chest open.
 * - Locked chest, no matching key: canApply fails. The action menu
 * will show this as a disabled "[key needed]" entry.
 *
 * Collapsing the previous Unlock + Open pair into one effect means the
 * menu shows one action ("open chest") instead of two, and the hero's
 * mental model is simpler: you open chests, sometimes you need a key.
 * The state machine of separate unlock-then-open serves no player
 * purpose.
 */
public class OpenChestEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Chest chest))
            return false;
        if (chest.getItems().isEmpty())
            return false; // nothing to show
        if (!chest.isLocked())
            return true; // unlocked: viewable
        if (chest.isOpen())
            return true; // unlocked earlier
        return hasMatchingKey(chest, ctx); // locked: need key
    }

    @Override
    public void apply(ActionContext ctx) {
        Chest chest = (Chest) ctx.getTarget();
        if (chest.isLocked()) {
            consumeMatchingKey(chest, ctx);
            chest.setLockId(null);
        }
        chest.setOpen(true);
        chest.requestView();
    }

    private boolean hasMatchingKey(Chest chest, ActionContext ctx) {
        if (!(ctx.getSource() instanceof Hero hero))
            return false;
        return hero.getInventory().getItems().stream()
                .filter(i -> i instanceof Key)
                .map(i -> (Key) i)
                .anyMatch(k -> chest.getLockId().equals(k.getUnlocks()));
    }

    private void consumeMatchingKey(Chest chest, ActionContext ctx) {
        Hero hero = (Hero) ctx.getSource();
        Key matchingKey = hero.getInventory().getItems().stream()
                .filter(i -> i instanceof Key)
                .map(i -> (Key) i)
                .filter(k -> chest.getLockId().equals(k.getUnlocks()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "consumeMatchingKey called without a matching key — "
                                + "canApply should have prevented this"));
        hero.getInventory().removeItem(matchingKey);
    }
}