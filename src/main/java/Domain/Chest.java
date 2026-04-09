package Domain;

import java.util.ArrayList;
import java.util.List;

public class Chest extends GameObject {

    private List<Item> items;

    public Chest() {
        this.items = new ArrayList<>(); // ADD THIS
    }

    public List<Item> getItems() {
        return items; // was: return null;
    }
}
