package domain.gameobjects;

import java.util.ArrayList;
import java.util.List;

import domain.action.Action;
import domain.world.Targetable;

public class GameObject implements Targetable {

    private String name;
    private String type;
    private int x;
    private int y;
    private List<Action> actions;

    public GameObject() {
        this.actions = new ArrayList<>();
    }

    // From Diagram 7 (Display): returns list of available interactions/actions
    public List<Action> getInteractions() {
        return actions;
    }

    public void addAction(Action action) {
        actions.add(action);
    }

    public void removeAction(Action action) {
        actions.remove(action);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getTileX() {
        return x;
    }

    public void setTileX(int x) {
        this.x = x;
    }

    public int getTileY() {
        return y;
    }

    public void setTileY(int y) {
        this.y = y;
    }
}
