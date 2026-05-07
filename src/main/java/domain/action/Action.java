package domain.action;

/**
 * An invocable interaction associated with a GameObject or Item.
 *
 * Actions are surfaced to the player through the right-click menu. When
 * selected, an Action is invoked with an ActionContext that bundles the
 * target, the source character, and the World it operates on.
 *
 * The default implementation is CompositeAction, which decomposes an
 * action into a list of small reusable Effects. Custom Action subclasses
 * are appropriate only when the logic genuinely doesn't fit the effect
 * composition model — these should be rare.
 */
public interface Action {

    /**
     * The verb name displayed in the action menu (e.g. "take", "eat").
     * The full menu text is composed at render time as "<verb> <target name>".
     */
    String getActionName();

    /**
     * Whether this action can currently be performed.
     * The UI uses this to gate menu enablement (grayed-out items in the
     * spec's "TAKE [can't pick object]" example). Implementations should
     * be pure reads — no mutations.
     */
    boolean canExecute(ActionContext ctx);

    /**
     * Executes the action. Implementations must check canExecute first
     * and no-op if it returns false. Most implementations delegate to
     * a list of Effects (see CompositeAction).
     */
    void execute(ActionContext ctx);
}