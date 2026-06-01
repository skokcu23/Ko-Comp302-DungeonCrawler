package domain.gameobjects;

import java.util.ArrayList;
import java.util.List;

/**
 * A static, non-walkable map feature (missing brick, water pipe,
 * gargoyle pool) that may conceal items. Mirrors Chest: SEARCH reveals
 * the contents in a dialog, and the player acts on each item through
 * the standard action pipeline.
 *
 * Like Chest, "searched" is idempotent state, while requestView() fires
 * an event on every call so the dialog can be reopened while items
 * remain.
 */
public class SearchableLocation extends GameObject {

    private final List<Item> items = new ArrayList<>();
    private boolean searched = false;

    public SearchableLocation(String type) {
        setType(type);
        setName("Searchable Location");
    }

    public List<Item> getItems() {
        return items;
    }

    public boolean isSearched() {
        return searched;
    }

    /** State only — idempotent, fires no event. */
    public void setSearched(boolean v) {
        searched = v;
    }

    /** Fires the view event every call, so the location can be reopened. */
    public void requestView() {
        SearchableEventBus.fireSearched(this);
    }
}