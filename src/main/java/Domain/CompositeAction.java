package Domain;

import java.util.List;

import Interfaces.Effect;

/**
 * An Action implemented as an ordered list of Effects.
 *
 * This is the default Action implementation for the game. Most actions
 * (TAKE, EAT, DRINK, EQUIP, READ, OPEN, BREAK, DISCARD, SEARCH) are
 * expressed as a list of small reusable effects rather than as a
 * dedicated Action subclass.
 *
 * Failure model: canExecute returns true only if every effect's
 * canApply returns true. If canExecute is false at the moment of
 * invocation, execute does nothing — this is the "all or nothing"
 * guarantee that keeps the world consistent.
 *
 * The UI uses canExecute to decide whether the action's menu item
 * should be enabled or shown grayed out. The action's display name is
 * "<verb> <target name>" (e.g. "take red potion") composed at render
 * time, not stored on the Action.
 */
public class CompositeAction implements Action {

    private final String name;
    private final List<Effect> effects;

    public CompositeAction(String name, List<Effect> effects) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Action name must be non-blank");
        }
        if (effects == null) {
            throw new IllegalArgumentException("Effects list must not be null");
        }
        this.name = name;
        // Defensive copy: callers shouldn't be able to mutate the action
        // by editing the list they passed in.
        this.effects = List.copyOf(effects);
    }

    @Override
    public String getActionName() {
        return name;
    }

    /**
     * True only if every effect in the chain reports canApply.
     * Used by the UI to gate menu enablement and by execute as the
     * precondition gate.
     */
    public boolean canExecute(ActionContext ctx) {
        for (Effect e : effects) {
            if (!e.canApply(ctx)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Run the effect chain if all preconditions pass. If any effect's
     * canApply returns false, no effect runs — the action is a no-op.
     */
    public void execute(ActionContext ctx) {
        if (!canExecute(ctx)) {
            return;
        }
        for (Effect e : effects) {
            e.apply(ctx);
        }
    }

    // ============================================================
    // Legacy interop: the old Action interface still has
    // execute(int x, int y, GameManager). Until the migration is
    // complete (steps 5–6 of the roadmap), this is a stub that
    // does nothing. The real entry point is execute(ActionContext).
    // ============================================================
    @Override
    public void execute(int x, int y, Controller.GameManager gameManager) {
        throw new UnsupportedOperationException(
                "CompositeAction does not support the legacy execute signature; " +
                        "use execute(ActionContext) instead. The migration to remove the " +
                        "legacy signature is steps 5–6 of the action refactor.");
    }
}