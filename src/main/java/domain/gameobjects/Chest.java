package domain.gameobjects;

import java.util.ArrayList;
import java.util.List;

public class Chest extends GameObject {

    private List<Item> items;
    private String lockId; // null = unlocked (OPEN directly); non-null = needs key

    public Chest(String type) {
        this.setName(type);
        this.setType(type);
        this.items = new ArrayList<>();
    }

    public List<Item> getItems() { return items; }

    public String getLockId() { return lockId; }
    public void setLockId(String lockId) { this.lockId = lockId; }

    public boolean isLocked() { return lockId != null; }

    private boolean open = false;
    public boolean isOpen()        { return open; }
    public void setOpen(boolean v) { open = v; }
}