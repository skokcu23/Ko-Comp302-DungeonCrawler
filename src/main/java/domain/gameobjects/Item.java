package domain.gameobjects;

/**
 * Base class for all pickup-able items. Items are GameObjects that can
 * be carried in the hero's inventory. Concrete subclasses include
 * Weapon, Consumable, Scroll, Key, and GenericItem.
 *
 * Item is abstract because every item must commit to a kind. There is
 * no such thing as "just an Item" — gems are GenericItems, swords are
 * MeleeWeapons, potions are Consumables, etc. This forces honest
 * categorization and prevents the old Item.stats overloading where one
 * field meant different things for different types.
 */
public abstract class Item extends GameObject {

    public Item() {
    }

    public Item(String type) {
        this.setType(type);
        this.setName(type);
    }
}