// domain/action/effects/FinishGameEffect.java

package domain.action.effects;

import domain.action.ActionContext;
import controller.PlayManager;

public class FinishGameEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        return true;
    }

    @Override
    public void apply(ActionContext ctx) {
        if (ctx.getWorld() instanceof PlayManager playManager) {
            playManager.setGameWon(true);
        }
    }
}