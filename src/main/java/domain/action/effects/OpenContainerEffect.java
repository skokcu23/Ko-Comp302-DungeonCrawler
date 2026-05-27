package domain.action.effects;

import domain.action.ActionContext;
import domain.gameobjects.Chest;

public class OpenContainerEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        return ctx.getTarget() instanceof Chest chest && !chest.isLocked();
    }

    @Override
    public void apply(ActionContext ctx) {
        // Mark chest as opened so GameScreen knows to show the UI.
        // Actual item transfer happens in the dialog.
        Chest chest = (Chest) ctx.getTarget();
        chest.setOpen(true); // add this flag to Chest
    }
}