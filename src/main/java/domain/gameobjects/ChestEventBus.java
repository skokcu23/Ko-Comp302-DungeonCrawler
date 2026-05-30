package domain.gameobjects;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Single channel for chest events. Any chest's state change publishes
 * here; any subscriber listens to all chests at once. This means UI
 * code subscribes once at startup rather than walking the map and
 * subscribing to each chest individually.
 *
 * CopyOnWriteArrayList because subscribers may register or fire
 * follow-up actions during a publish; concurrent modification would
 * otherwise blow up.
 *
 * Static accessor is intentional. The bus is a piece of cross-cutting
 * infrastructure with no per-game state; a singleton fits. If we later
 * want different buses for different game sessions, we'll inject it
 * properly — for now this is the lowest-friction choice that doesn't
 * regress correctness.
 */
public final class ChestEventBus {

    private static final List<ChestListener> LISTENERS = new CopyOnWriteArrayList<>();

    public static void subscribe(ChestListener listener) {
        LISTENERS.add(listener);
    }

    public static void unsubscribe(ChestListener listener) {
        LISTENERS.remove(listener);
    }

    /** Publishes an "opened" event for the given chest to all subscribers. */
    static void fireOpened(Chest chest) {
        for (ChestListener l : LISTENERS) {
            l.onChestOpened(chest);
        }
    }

    private ChestEventBus() {
    }
}