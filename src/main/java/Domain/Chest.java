package Domain;

import java.util.ArrayList;
import java.util.List;

public class Chest extends GameObject {

    private List<Item> items;

    public Chest(String type) {
        this.setName(type);
        this.setType(type);
        this.items = new ArrayList<>();
        this.addAction(Actions.OPEN);
    }

    public List<Item> getItems() {
        return items; // was: return null;
    }
}
