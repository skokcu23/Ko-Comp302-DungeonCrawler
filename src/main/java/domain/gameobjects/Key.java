package domain.gameobjects;

/**
 * Keys unlock specific containers. Currently a marker class; when
 * USE-with-key is implemented, this will hold an unlocks() reference
 * matching against a chest's lock identifier.
 */
public class Key extends Item {
    private String unlocks; // matches a Chest's lockId

    public Key(String type) { super(type); }

    public String getUnlocks() { return unlocks; }
    public void setUnlocks(String unlocks) { this.unlocks = unlocks; }
}