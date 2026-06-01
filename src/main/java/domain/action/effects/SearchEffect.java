package domain.action.effects;

import domain.action.ActionContext;
import domain.gameobjects.SearchableLocation;

/**
 * SEARCH — reveals a searchable location's contents in a dialog.
 * Parallels OpenChestEffect: marks the location searched and fires the
 * view event (every call), so it can be reopened while items remain.
 *
 * canApply: target is a SearchableLocation with at least one item. An
 * emptied (fully looted) location offers nothing further and the action
 * disappears.
 */
public class SearchEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof SearchableLocation loc))
            return false;
        return !loc.getItems().isEmpty();
    }

    @Override
    public void apply(ActionContext ctx) {
        SearchableLocation loc = (SearchableLocation) ctx.getTarget();
        loc.setSearched(true);
        loc.requestView();
    }
}