package Domain;

public class Action {
    String actionName;
    private Runnable handler;

    public Action(String actionName) {
        this.actionName = actionName;
    }

    public Action(String actionName, Runnable handler) {
        this.actionName = actionName;
        this.handler = handler;
    }

    public String getActionName() {
        return actionName;
    }

    public void execute() {
        if (handler != null) handler.run();
    }
}