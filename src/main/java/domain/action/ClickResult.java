package domain.action;

import java.util.List;

import domain.world.Targetable;

/**
 * The result of clicking on something interactable in the world.
 * Bundles the targeted object together with its available actions so the
 * UI can display a menu and invoke actions without re-deriving the target.
 *
 * Returned by PlayManager.clickObject and PlayManager.clickInventoryItem.
 * Either field may be null if the click was on nothing interactable —
 * callers should check getTarget() != null before using.
 */
public final class ClickResult {

    private final Targetable target;
    private final List<Action> actions;

    public ClickResult(Targetable target, List<Action> actions) {
        this.target = target;
        this.actions = actions;
    }

    public Targetable getTarget() {
        return target;
    }

    public List<Action> getActions() {
        return actions;
    }

    /** Returns true if this click landed on something interactable. */
    public boolean isValid() {
        return target != null && actions != null && !actions.isEmpty();
    }
}