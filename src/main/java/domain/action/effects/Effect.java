package domain.action.effects;

import domain.action.ActionContext;

/**
 * An atomic, named state change applied as part of an Action.
 *
 * Effects compose: a complex Action is a list of small Effects executed in
 * order. Each Effect describes a single delta to game state — never a
 * behavior over time (that's what Status is for) and never a one-shot UI
 * concern (handle that in the action's caller).
 *
 * Failure model: every Effect declares a canApply precondition. A
 * CompositeAction runs canApply on every effect first; only if all pass
 * does it run apply. This avoids partial-application bugs where one
 * effect commits and a later one fails, leaving the world in a half-state.
 *
 * Contract: if canApply(ctx) returns true, apply(ctx) must succeed.
 * Effects that violate this contract will produce inconsistent state.
 */
public interface Effect {

    /**
     * Whether this effect can currently be applied given the context.
     * Must be a pure check — do not mutate state here.
     */
    boolean canApply(ActionContext ctx);

    /**
     * Apply the state change. Called only after canApply has returned true
     * for every effect in the composite chain.
     */
    void apply(ActionContext ctx);
}