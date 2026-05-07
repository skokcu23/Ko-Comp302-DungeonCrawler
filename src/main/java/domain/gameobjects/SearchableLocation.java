package domain.gameobjects;

public class SearchableLocation extends GameObject {

    private Item hiddenItem;

    public SearchableLocation() {
    }

    public Item search() {
        Item found = hiddenItem;
        hiddenItem = null; // item can only be found once
        return found; // was: return null;
    }

    public boolean hasHiddenItem() {
        return hiddenItem != null; // was: return false;
    }

    public void setHiddenItem(Item item) {
        this.hiddenItem = item; // was: empty body
    }
}
