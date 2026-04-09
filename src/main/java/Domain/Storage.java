package Domain;

import java.util.ArrayList;
import java.util.List;

public class Storage extends GameObject {

    private int size;
    private List<Item> storedItems;

    public Storage() {
        this.storedItems = new ArrayList<>(); // ADD THIS
    }

    public List<Item> getStoredItems() {
        return storedItems; // was: return null;
    }

    public boolean addItem(Item item) {
        storedItems.add(item); // was: return false;
        return true;
    }

    public boolean removeItem(Item item) {
        return storedItems.remove(item); // was: return false;
    }
}
