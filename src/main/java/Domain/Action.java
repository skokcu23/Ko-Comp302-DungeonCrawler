package Domain;

import Controller.GameManager;
import Controller.PlayManager;

public interface Action {
    String getActionName();

    void execute(int x, int y, GameManager gameManager);
}

final class Actions {
    public static final Action TAKE = new TakeAction();
    public static final Action USE = new UseAction();
    public static final Action DRINK = new DrinkAction();
    public static final Action EQUIP = new EquipAction();
    public static final Action EAT = new EatAction();
    public static final Action READ = new ReadAction();
    public static final Action OPEN = new OpenAction();

    private Actions() {
    }
}

final class TakeAction implements Action {
    @Override
    public String getActionName() {
        return "take";
    }

    // X and Y are the tile coordinates of the object being interacted with
    @Override
    public void execute(int x, int y, GameManager gameManager) {
        PlayManager playManager = gameManager.getPlayManager();
        GameObject object = playManager.takeItem(x, y);

        // if the item was successfully taken, remove the "take" action from the object.
        if (object != null) {
            object.removeAction(this);
        }
    }
}

final class UseAction implements Action {
    @Override
    public String getActionName() {
        return "use";
    }

    @Override
    public void execute(int x, int y, GameManager gameManager) {
        // ...
    }
}

final class DrinkAction implements Action {
    @Override
    public String getActionName() {
        return "drink";
    }

    @Override
    public void execute(int x, int y, GameManager gameManager) {
        // ...
    }
}

final class EatAction implements Action {
    @Override
    public String getActionName() {
        return "eat";
    }

    @Override
    public void execute(int x, int y, GameManager gameManager) {
        // ...
    }
}

final class EquipAction implements Action {
    @Override
    public String getActionName() {
        return "equip";
    }

    @Override
    public void execute(int x, int y, GameManager gameManager) {
        // ...
    }
}

final class ReadAction implements Action {
    @Override
    public String getActionName() {
        return "read";
    }

    @Override
    public void execute(int x, int y, GameManager gameManager) {
        PlayManager playManager = gameManager.getPlayManager();
        playManager.summonShadowClone();

    }
}

final class OpenAction implements Action {
    @Override
    public String getActionName() {
        return "open";
    }

    @Override
    public void execute(int x, int y, GameManager gameManager) {
        // ...
    }
}

/*
 * public class Action {
 * String actionName;
 * private Runnable handler;
 * 
 * public Action(String actionName) {
 * this.actionName = actionName;
 * }
 * 
 * public Action(String actionName, Runnable handler) {
 * this.actionName = actionName;
 * this.handler = handler;
 * }
 * 
 * public String getActionName() {
 * return actionName;
 * }
 * 
 * public void execute(int x, int y, ) {
 * if (handler != null) handler.run();
 * }
 * }
 */