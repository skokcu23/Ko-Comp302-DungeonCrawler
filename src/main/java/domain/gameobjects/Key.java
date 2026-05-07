package domain.gameobjects;

/**
 * Keys unlock specific containers. Currently a marker class; when
 * USE-with-key is implemented, this will hold an unlocks() reference
 * matching against a chest's lock identifier.
 */
public class Key extends Item {

    public Key(String type) {
        super(type);
    }
}