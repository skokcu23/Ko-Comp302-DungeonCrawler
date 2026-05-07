package domain.gameobjects;

/**
 * Magical scrolls that cast spells when read. The actual spell behavior
 * lives in the action attached to the scroll (e.g., READ_SHADOW_SCROLL
 * spawns a shadow clone). This class is currently a marker — it
 * distinguishes scrolls from other items but doesn't hold spell data
 * itself.
 *
 * Future expansion: scrolls might hold a per-instance mana cost,
 * remaining uses, or a reference to which spell action they cast.
 */
public class Scroll extends Item {

    public Scroll(String type) {
        super(type);
    }
}