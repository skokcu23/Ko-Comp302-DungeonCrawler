package domain.character;

import java.util.ArrayList;
import java.util.List;

import config.GameConfig;
import domain.gameobjects.Inventory;
import domain.gameobjects.Item;
import domain.gameobjects.Weapon;
import domain.motion.MotionObserver;

public class Hero extends Character {

    private Inventory inventory;
    private Weapon equippedWeapon; // was: Item equippedWeapon
    private final List<MotionObserver> motionObservers = new ArrayList<>();
    private double energyAccumulator = 0.0;
    private double energy_drain_per_sec;

    public Hero() {
        this.inventory = new Inventory();
        this.setSpeed(GameConfig.HERO_SPEED); // ADD THIS LINE
        this.energy_drain_per_sec = GameConfig.ENERGY_DRAIN_PER_SECOND;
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

    public void addMotionObserver(MotionObserver observer) {
        motionObservers.add(observer);
    }

    public void removeMotionObserver(MotionObserver observer) {
        motionObservers.remove(observer);
    }

    /**
     * Notify all observers of this frame's intended motion.
     * Called by the controller layer after input translation and before
     * collision processing.
     *
     * Defensive copy: an observer's reaction (typically the clone moving
     * itself) might in turn cause clone removal, which would unsubscribe
     * mid-iteration. Iterating a copy avoids ConcurrentModificationException
     * without forcing observers to defer their cleanup.
     */
    public void notifyMotion(double Vx, double Vy, double deltaTime) {
        List<MotionObserver> snapshot = new ArrayList<>(motionObservers);
        for (MotionObserver o : snapshot) {
            o.onHeroMotion(Vx, Vy, deltaTime);
        }
    }

    public void onTick(double deltaTime) {
        if (getVx() == 0 && getVy() == 0) {
            return;
        }
        energyAccumulator += energy_drain_per_sec * deltaTime;
        int drain = (int) energyAccumulator;
        if (drain >= 1) {
            energyAccumulator -= drain;
            getStats().modifyBy(StatType.ENERGY, -drain);
        }
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Weapon getEquippedWeapon() { // was: Item
        return equippedWeapon;
    }

    public void setEquippedWeapon(Weapon weapon) { // was: Item weapon
        this.equippedWeapon = weapon;
    }

}
