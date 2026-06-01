package domain.gameobjects;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Single channel for searchable-location events, mirroring
 * ChestEventBus. UI subscribes once; any location publishes here.
 */
public final class SearchableEventBus {

    private static final List<SearchableListener> LISTENERS = new CopyOnWriteArrayList<>();

    public static void subscribe(SearchableListener listener) {
        LISTENERS.add(listener);
    }

    public static void unsubscribe(SearchableListener listener) {
        LISTENERS.remove(listener);
    }

    /** Publishes a "searched" event to all subscribers. */
    static void fireSearched(SearchableLocation location) {
        for (SearchableListener l : LISTENERS) {
            l.onSearched(location);
        }
    }

    private SearchableEventBus() {
    }
}