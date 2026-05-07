package domain.gameobjects;

import java.util.ArrayList;
import java.util.List;

public class Storage extends GameObject {

    private int size;
    private List<Item> storedItems;

    public Storage(String type) {
        this.storedItems = new ArrayList<>();
        this.setName(type);
        this.setType(type);
    }

    public List<Item> getStoredItems() {
        return storedItems;
    }

    public boolean addItem(Item item) {
        storedItems.add(item);
        return true;
    }

    public boolean removeItem(Item item) {
        return storedItems.remove(item);
    }
}
