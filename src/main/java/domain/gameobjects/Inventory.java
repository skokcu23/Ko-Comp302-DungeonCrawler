package domain.gameobjects;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;

public class Inventory {

    private int size;
    private List<Item> items;

    public Inventory() {
        this.size = GameConfig.INVENTORY_MAX_SIZE;
        this.items = new ArrayList<>();
    }

    public int getSize() {
        return size;
    }

    public List<Item> getItems() {
        return items;
    }

    // Adds an item to the inventory if there is space
    // Returns true if successfully added, false if inventory is full
    public boolean addItem(Item item) {
        if (isFull()) {
            return false;
        }
        items.add(item);
        return true;
    }

    // Removes an item from the inventory
    // Returns true if the item was found and removed, false otherwise
    public boolean removeItem(Item item) {
        return items.remove(item);
    }

    // Returns true if the inventory has reached its maximum capacity
    public boolean isFull() {
        return items.size() >= size;
    }

    // Returns true if the inventory contains no items
    public boolean isEmpty() {
        return items.isEmpty();
    }

    // Returns the item at the given index, or null if index is invalid
    public Item getItem(int index) {
        if (index >= 0 && index < items.size()) {
            return items.get(index);
        }
        return null;
    }
}
