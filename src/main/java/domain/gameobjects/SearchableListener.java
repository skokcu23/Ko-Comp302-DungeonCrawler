package domain.gameobjects;

/** Domain-side listener for searchable-location events. */
public interface SearchableListener {
    /** Fired when a searchable location is searched (its contents viewed). */
    void onSearched(SearchableLocation location);
}