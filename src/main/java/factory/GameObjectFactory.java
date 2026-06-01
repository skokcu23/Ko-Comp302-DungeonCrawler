package factory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import config.GameConfig;
import domain.action.Actions;
import domain.character.Stats;
import domain.gameobjects.Armor;
import domain.gameobjects.Chest;
import domain.gameobjects.Consumable;
import domain.gameobjects.GameObject;
import domain.gameobjects.GenericItem;
import domain.gameobjects.Item;
import domain.gameobjects.Key;
import domain.gameobjects.MeleeWeapon;
import domain.gameobjects.Obstacle;
import domain.gameobjects.RangedWeapon;
import domain.gameobjects.Ring;
import domain.gameobjects.Scroll;
import domain.gameobjects.SearchableLocation;
import domain.gameobjects.Storage;
import domain.gameobjects.ThrustWeapon;
import domain.world.Map;

public class GameObjectFactory {

    /**
     * Generates a unique lock id string. Used to pair a locked chest with
     * its key. Uniqueness within a game session is sufficient — collisions
     * across sessions don't matter.
     */
    private final AtomicInteger lockIdCounter = new AtomicInteger();

    public GameObjectFactory() {
    }

    // From Diagram 1 (Design Map): creates a new Map instance
    public Map createMap() {
        Map map = new Map();
        return map;
    }

    // From Diagram 1 (Design Map): creates a GameObject based on the given type
    // string
    // The type determines which subclass to instantiate
    public GameObject createObject(String type) {
        GameObject object;

        switch (type) {
            case "wall":
                object = new Obstacle(type);
                break;

            case "column":
                object = new Obstacle(type);
                break;

            case "chest": {
                Chest chest = new Chest(type);
                chest.addAction(Actions.OPEN_CHEST);
                object = chest;
                break;
            }
            case "crate":
                object = new Storage(type);
                break;

            case "candle":
                object = new Obstacle(type); // non-walkable decorative tile
                break;

            case "potion": {
                Consumable potion = new Consumable(type);
                potion.addAction(Actions.TAKE);
                potion.addAction(Actions.EAT);
                potion.addAction(Actions.DISCARD);
                Stats heal = new Stats();
                heal.setHp(GameConfig.POTION_HEAL_AMOUNT);
                potion.setRestoreStats(heal);
                object = potion;
                break;
            }

            case "food": {
                Consumable food = new Consumable(type);
                food.addAction(Actions.TAKE);
                food.addAction(Actions.EAT);
                food.addAction(Actions.DISCARD);
                Stats nourish = new Stats();
                nourish.setEnergy(GameConfig.FOOD_ENERGY_AMOUNT);
                food.setRestoreStats(nourish);
                object = food;
                break;
            }

            case "key":
                Key key = new Key(type);
                key.addAction(Actions.TAKE);
                key.addAction(Actions.DISCARD);
                object = key;
                break;

            case "gem":
                object = new GenericItem(type);
                object.addAction(Actions.TAKE);
                object.addAction(Actions.DISCARD);
                break;

            case "sword": {
                MeleeWeapon sword = new MeleeWeapon(
                        type,
                        GameConfig.SWORD_ATK,
                        GameConfig.SWORD_COOLDOWN_SECONDS);
                sword.addAction(Actions.TAKE);
                sword.addAction(Actions.EQUIP);
                sword.addAction(Actions.UNEQUIP);
                sword.addAction(Actions.DISCARD);
                object = sword;
                break;
            }

            case "bow": {
                RangedWeapon bow = new RangedWeapon(
                        type,
                        GameConfig.BOW_ATK,
                        GameConfig.BOW_COOLDOWN_SECONDS,
                        GameConfig.BOW_PROJECTILE_SPEED,
                        GameConfig.BOW_MAX_RANGE);
                bow.addAction(Actions.TAKE);
                bow.addAction(Actions.EQUIP);
                bow.addAction(Actions.UNEQUIP);
                bow.addAction(Actions.DISCARD);
                object = bow;
                break;
            }

            case "armor": {
                // Armor stays in inventory when equipped; swapping removes old DEF bonus.
                Armor armor = new Armor(type, GameConfig.ARMOR_DEF_BONUS);
                armor.addAction(Actions.TAKE);
                armor.addAction(Actions.EQUIP_ARMOR);
                armor.addAction(Actions.UNEQUIP);
                armor.addAction(Actions.DISCARD);
                object = armor;
                break;
            }

            case "ring": {
                Ring ring = new Ring(type);
                ring.addAction(Actions.TAKE);
                ring.addAction(Actions.EQUIP_RING);
                ring.addAction(Actions.UNEQUIP);
                ring.addAction(Actions.DISCARD);
                object = ring;
                break;
            }

            case "scroll": {
                Scroll scroll = new Scroll(type);
                scroll.addAction(Actions.TAKE);
                scroll.addAction(Actions.READ_SHADOW_SCROLL);
                scroll.addAction(Actions.DISCARD);
                object = scroll;
                break;
            }

            case "sword_fancy": {
                MeleeWeapon swordFancy = new MeleeWeapon(
                        type,
                        GameConfig.SWORD_FANCY_ATK,
                        GameConfig.SWORD_FANCY_COOLDOWN_SECONDS,
                        GameConfig.MELEE_ARC_RADIUS,
                        GameConfig.SWORD_FANCY_ARC_HALF_ANGLE_DEG);
                swordFancy.addAction(Actions.TAKE);
                swordFancy.addAction(Actions.EQUIP);
                swordFancy.addAction(Actions.UNEQUIP);
                swordFancy.addAction(Actions.DISCARD);
                object = swordFancy;
                break;
            }

            case "sword_dark": {
                MeleeWeapon swordDark = new MeleeWeapon(
                        type,
                        GameConfig.SWORD_DARK_ATK,
                        GameConfig.SWORD_DARK_COOLDOWN_SECONDS);
                swordDark.addAction(Actions.TAKE);
                swordDark.addAction(Actions.EQUIP);
                swordDark.addAction(Actions.UNEQUIP);
                swordDark.addAction(Actions.DISCARD);
                object = swordDark;
                break;
            }

            case "axe": {
                MeleeWeapon axe = new MeleeWeapon(
                        type,
                        GameConfig.AXE_ATK,
                        GameConfig.AXE_COOLDOWN_SECONDS,
                        GameConfig.AXE_ARC_RADIUS,
                        GameConfig.AXE_ARC_HALF_ANGLE_DEG);
                axe.addAction(Actions.TAKE);
                axe.addAction(Actions.EQUIP);
                axe.addAction(Actions.UNEQUIP);
                axe.addAction(Actions.DISCARD);
                object = axe;
                break;
            }

            case "hammer": {
                MeleeWeapon hammer = new MeleeWeapon(
                        type,
                        GameConfig.HAMMER_ATK,
                        GameConfig.HAMMER_COOLDOWN_SECONDS,
                        GameConfig.HAMMER_ARC_RADIUS,
                        GameConfig.HAMMER_ARC_HALF_ANGLE_DEG);
                hammer.addAction(Actions.TAKE);
                hammer.addAction(Actions.EQUIP);
                hammer.addAction(Actions.UNEQUIP);
                hammer.addAction(Actions.DISCARD);
                object = hammer;
                break;
            }

            case "staff": {
                MeleeWeapon staff = new MeleeWeapon(
                        type,
                        GameConfig.STAFF_ATK,
                        GameConfig.STAFF_COOLDOWN_SECONDS,
                        GameConfig.STAFF_ARC_RADIUS,
                        GameConfig.STAFF_ARC_HALF_ANGLE_DEG);
                staff.addAction(Actions.TAKE);
                staff.addAction(Actions.EQUIP);
                staff.addAction(Actions.UNEQUIP);
                staff.addAction(Actions.DISCARD);
                object = staff;
                break;
            }

            case "dagger": {
                ThrustWeapon dagger = new ThrustWeapon(
                        type,
                        GameConfig.DAGGER_ATK,
                        GameConfig.DAGGER_COOLDOWN_SECONDS,
                        GameConfig.DAGGER_THRUST_LENGTH,
                        GameConfig.DAGGER_THRUST_WIDTH);
                dagger.addAction(Actions.TAKE);
                dagger.addAction(Actions.EQUIP);
                dagger.addAction(Actions.UNEQUIP);
                dagger.addAction(Actions.DISCARD);
                object = dagger;
                break;
            }

            case "spear": {
                ThrustWeapon spear = new ThrustWeapon(
                        type,
                        GameConfig.SPEAR_ATK,
                        GameConfig.SPEAR_COOLDOWN_SECONDS,
                        GameConfig.SPEAR_THRUST_LENGTH,
                        GameConfig.SPEAR_THRUST_WIDTH);
                spear.addAction(Actions.TAKE);
                spear.addAction(Actions.EQUIP);
                spear.addAction(Actions.UNEQUIP);
                spear.addAction(Actions.DISCARD);
                object = spear;
                break;
            }

            case "magic_staff": {
                RangedWeapon magicStaff = new RangedWeapon(
                        type,
                        GameConfig.MAGIC_STAFF_ATK,
                        GameConfig.MAGIC_STAFF_COOLDOWN_SECONDS,
                        GameConfig.MAGIC_STAFF_PROJECTILE_SPEED,
                        GameConfig.MAGIC_STAFF_MAX_RANGE);
                magicStaff.addAction(Actions.TAKE);
                magicStaff.addAction(Actions.EQUIP);
                magicStaff.addAction(Actions.UNEQUIP);
                magicStaff.addAction(Actions.DISCARD);
                object = magicStaff;
                break;
            }

            case "potion_blue": {
                Consumable manaPot = new Consumable(type);
                manaPot.addAction(Actions.TAKE);
                manaPot.addAction(Actions.EAT);
                manaPot.addAction(Actions.DISCARD);
                Stats restoreMana = new Stats();
                restoreMana.setMana(GameConfig.MANA_POTION_RESTORE_AMOUNT);
                manaPot.setRestoreStats(restoreMana);
                object = manaPot;
                break;
            }

            case "potion_green": {
                Consumable speedPot = new Consumable(type);
                speedPot.addAction(Actions.TAKE);
                speedPot.addAction(Actions.DRINK_SPEED_POTION);
                speedPot.addAction(Actions.DISCARD);
                object = speedPot;
                break;
            }

            case "ring_blue": {
                Ring ringBlue = new Ring(type, 0, GameConfig.RING_BLUE_DEF_BONUS);
                ringBlue.addAction(Actions.TAKE);
                ringBlue.addAction(Actions.EQUIP_RING);
                ringBlue.addAction(Actions.UNEQUIP);
                ringBlue.addAction(Actions.DISCARD);
                object = ringBlue;
                break;
            }

            case "searchable": {
                SearchableLocation loc = new SearchableLocation(type);
                loc.addAction(Actions.SEARCH);
                object = loc;
                break;
            }
            case "finish_scroll": {
                Scroll scroll = new Scroll(type);
                scroll.setName("Finish Game Scroll");

                scroll.addAction(Actions.TAKE);
                scroll.addAction(Actions.READ_FINISH_SCROLL);
                scroll.addAction(Actions.DISCARD);

                object = scroll;
                break;
            }
            default:
                object = new GameObject();
                break;
        }

        return object;
    }

    private String generateLockId() {
        return "lock_" + lockIdCounter.incrementAndGet();
    }

    /**
     * Locks the given chest with a freshly-generated lockId and creates the
     * matching key. The caller is responsible for placing the key on the map
     * (locked chests are unopenable if the key is never reachable).
     *
     * @return the key that unlocks this chest, with its unlocks field set.
     */
    public Key lockChestWithKey(Chest chest) {
        String lockId = generateLockId();
        chest.setLockId(lockId);
        Key key = (Key) createObject("key");
        key.setUnlocks(lockId);
        return key;
    }

    // From Diagram 4 (Randomly Place Items): creates n random items
    // Each item gets a random type from the available item types
    // and random but sensible stats (ATK for weapons, DEF for armors, etc.)
    public List<GameObject> createRandomItem(int n) {
        List<GameObject> items = new ArrayList<>();
        String[] itemTypes = GameConfig.ITEM_TYPES;
        java.util.Random random = new java.util.Random();

        for (int i = 0; i < n; i++) {
            String type = itemTypes[random.nextInt(itemTypes.length)];
            GameObject item = createObject(type);
            items.add(item);
        }

        return items;
    }

    /**
     * Fills a chest with random items using the spec's 8+/10 roll mechanic:
     * pick a random number 1-10, if it's >= CONTAINER_FILL_THRESHOLD (8) add
     * an item and roll again; otherwise stop. Same instance is filled
     * destructively.
     *
     * The result is a chest with anywhere from 0 to many items, biased toward
     * a small count (geometric distribution with p ≈ 0.3 of continuing).
     */
    /**
     * Fills a chest with random loot. Seeds one guaranteed item, then
     * applies the spec's 8+/10 roll mechanic for bonus items: roll 1-10,
     * if >= threshold add an item and roll again, else stop.
     *
     * The guaranteed seed exists because the pure 8+/10 mechanic leaves
     * ~70% of chests empty — correct on paper, but an empty chest is a
     * non-event for the player. One seed guarantees every chest is worth
     * opening; the bonus rolls add the variety the spec intends.
     */
    public void fillChestRandomly(Chest chest) {
        java.util.Random random = new java.util.Random();

        GameObject seed = createRandomItem(1).get(0);
        if (seed instanceof Item seedItem) {
            chest.getItems().add(seedItem);
        }

        while (true) {
            int roll = random.nextInt(GameConfig.CONTAINER_FILL_MAX_ROLL) + 1;
            if (roll < GameConfig.CONTAINER_FILL_THRESHOLD)
                break;
            GameObject loot = createRandomItem(1).get(0);
            if (loot instanceof Item item) {
                chest.getItems().add(item);
            }
        }
    }

    /** Fills a searchable location with random loot, same mechanic as chests. */
    public void fillSearchableRandomly(SearchableLocation loc) {
        java.util.Random random = new java.util.Random();
        GameObject seed = createRandomItem(1).get(0);
        if (seed instanceof Item seedItem)
            loc.getItems().add(seedItem);
        while (true) {
            int roll = random.nextInt(GameConfig.CONTAINER_FILL_MAX_ROLL) + 1;
            if (roll < GameConfig.CONTAINER_FILL_THRESHOLD)
                break;
            GameObject loot = createRandomItem(1).get(0);
            if (loot instanceof Item item)
                loc.getItems().add(item);
        }
    }
}
