package Domain;

import java.util.ArrayList;
import java.util.List;

public class Chest extends GameObject {

    private List<Item> items;

    public Chest(List<String> actionList) {
        this.items = new ArrayList<>(); // ADD THIS

        for (int i = 0; i < actionList.size(); i++) {
            this.addAction(new Action(actionList.get(i)));
        }
    }

    public List<Item> getItems() {
        return items; // was: return null;
    }
}
