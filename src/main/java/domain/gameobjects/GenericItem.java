package domain.gameobjects;

/**
 * An item with no special behavior — gems, valuables, decorative
 * pickups. Has only TAKE among standard actions. If a quest target
 * is a generic valuable (the spec's "find the diamond" objective),
 * it lives here.
 *
 * GenericItem exists because Item is abstract: not every item fits
 * Weapon/Consumable/Scroll/Key, and forcing them into one of those
 * categories would bring back the overloading problem.
 */
public class GenericItem extends Item {

    public GenericItem(String type) {
        super(type);
    }
}