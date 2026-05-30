package domain.gameobjects;

/**
 * Domain-side listener for chest state changes. UI components subscribe
 * through ChestEventBus to react to chest events without the domain
 * needing to know what they do.
 *
 * Kept as an interface (not a functional/lambda) because the
 * implementation in UI lives across multiple methods and benefits from
 * a named class with explicit semantics.
 */
public interface ChestListener {
    /** Fired when a chest transitions from closed to open. */
    void onChestOpened(Chest chest);
}