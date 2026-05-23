package domain.gameobjects;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;

public class Inventory {
    /**
 * OVERVIEW:
 *   Inventory is a mutable, bounded collection of Items that a character
 *   can carry. It holds between 0 and size items at any time.
 *   Typical element: Inventory { [sword, potion, gem], size=8 }
 *
 * ABSTRACTION FUNCTION:
 *   AF(this) = a sequence of items this.items[0..items.size()-1]
 *              where items.size() <= this.size
 *
 * REPRESENTATION INVARIANT:
 *   - items != null
 *   - size == GameConfig.INVENTORY_MAX_SIZE  (fixed capacity, never changes)
 *   - 0 <= items.size() <= size
 *   - items contains no null entries
 */
    public boolean repOk() {
    if (items == null) return false;
    if (size != GameConfig.INVENTORY_MAX_SIZE) return false;
    if (items.size() > size) return false;
    for (Item item : items) {
        if (item == null) return false;
    }
    return true;
}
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
