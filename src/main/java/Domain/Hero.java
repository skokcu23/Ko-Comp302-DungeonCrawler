package Domain;

import Technical.GameConfig;

public class Hero extends Character {

    private Inventory inventory;
    private Item equippedWeapon; // NEW

    public Hero() {
        this.inventory = new Inventory();
        this.setSpeed(GameConfig.HERO_SPEED); // ADD THIS LINE
    }

    // From Diagram 8 (Pick an Item): attempts to place an item into the hero's
    // inventory
    // Returns true if the item was successfully added, false if inventory is full
    public boolean placeInventory(Item item) {
        if (inventory.isFull()) {
            return false;
        }
        System.out.println("Item added to inventory: ");
        return inventory.addItem(item);
    }

    // From Diagram 10 (Eat Item): applies stat changes from a consumed item to the
    // hero
    // Adds the item's stat values to the hero's current stats
    // Returns true if stats were successfully updated
    public boolean updateStats(Stats stat) {
        Stats heroStats = getStats();
        if (heroStats == null || stat == null) {
            return false;
        }

        heroStats.setHp(heroStats.getHp() + stat.getHp());
        heroStats.setMana(heroStats.getMana() + stat.getMana());
        heroStats.setStr(heroStats.getStr() + stat.getStr());
        heroStats.setDef(heroStats.getDef() + stat.getDef());
        heroStats.setEnergy(heroStats.getEnergy() + stat.getEnergy());

        return true;
    }

    public boolean removeFromInventory(Item item) {
        boolean removed = inventory.removeItem(item);
        if (removed && item == equippedWeapon) {
            equippedWeapon = null;
        }
        return removed;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Item getEquippedWeapon() {
        return equippedWeapon;
    }

    public void setEquippedWeapon(Item equippedWeapon) {
        this.equippedWeapon = equippedWeapon;
    }

}
