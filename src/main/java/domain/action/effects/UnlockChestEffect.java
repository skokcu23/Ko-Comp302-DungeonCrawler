package domain.action.effects;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.Key;

public class UnlockChestEffect implements Effect {

    @Override
    public boolean canApply(ActionContext ctx) {
        if (!(ctx.getTarget() instanceof Chest chest))
            return false;
        if (!chest.isLocked())
            return false;

        // Hero must have a Key whose unlocks field matches this chest's lockId
        Hero hero = (Hero) ctx.getSource();
        return hero.getInventory().getItems().stream()
                .filter(i -> i instanceof Key)
                .map(i -> (Key) i)
                .anyMatch(k -> chest.getLockId().equals(k.getUnlocks()));
    }

    @Override
    public void apply(ActionContext ctx) {
        Chest chest = (Chest) ctx.getTarget();
        Hero hero = (Hero) ctx.getSource();

        // Find the matching key and remove it from inventory
        Key matchingKey = hero.getInventory().getItems().stream()
                .filter(i -> i instanceof Key)
                .map(i -> (Key) i)
                .filter(k -> chest.getLockId().equals(k.getUnlocks()))
                .findFirst().orElse(null);

        if (matchingKey != null) {
            hero.getInventory().removeItem(matchingKey);    
        }

        // Unlock the chest and mark it open
        chest.setLockId(null);
        chest.setOpen(true);
    }
}