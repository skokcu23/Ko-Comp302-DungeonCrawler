package domain.action;

import java.util.List;

import domain.action.effects.AddToInventoryEffect;
import domain.action.effects.AttackEffect;
import domain.action.effects.ConsumeStatBonusEffect;
import domain.action.effects.DiscardEffect;
import domain.action.effects.EnsureInInventoryEffect;
import domain.action.effects.EquipArmorEffect;
import domain.action.effects.EquipRingEffect;
import domain.action.effects.EquipWeaponEffect;
import domain.action.effects.FinishGameEffect;
import domain.action.effects.OpenChestEffect;
import domain.action.effects.RemoveFromInventoryEffect;
import domain.action.effects.RemoveItemFromAnywhereEffect;
import domain.action.effects.RemoveItemFromWorldEffect;
import domain.action.effects.SearchEffect;
import domain.action.effects.SpawnCloneEffect;
import domain.action.effects.SpeedBoostEffect;
import domain.action.effects.UnequipEffect;
import domain.action.effects.FinishGameEffect;

/**
 * Centralized constants for the standard action types. Each constant is
 * a single shared, stateless CompositeAction instance — actions hold no
 * per-invocation state, so sharing across all targets is safe.
 */
public final class Actions {

        /**
         * TAKE — moves a ground/chest item into the inventory.
         *
         * Effect order is deliberate: add to inventory FIRST, remove from the
         * world SECOND. The CompositeAction gate checks every canApply up
         * front, so a full inventory stops the action before anything runs.
         * Ordering add-before-remove also keeps TAKE correct under any future
         * per-effect execution model: the world is only mutated after the
         * item is safely stored. (Remove uses the world-only effect, not the
         * "anywhere" one, because by apply-time the item is already in the
         * inventory — an "anywhere" scan would find it there and undo the add.)
         */
        public static final Action TAKE = new CompositeAction(
                        "take",
                        List.of(new AddToInventoryEffect(),
                                        new RemoveItemFromWorldEffect()));

        /**
         * EAT — consumes a food/potion. Applies its restore-stats, then
         * removes it from wherever it lives (inventory, ground, or chest),
         * so the player can eat directly off the ground or out of a chest.
         */
        public static final Action EAT = new CompositeAction(
                        "eat",
                        List.of(new ConsumeStatBonusEffect(),
                                        new RemoveItemFromAnywhereEffect()));

        /**
         * EQUIP — equips a weapon. EnsureInInventoryEffect pulls the weapon
         * into the inventory first (if it's on the ground/in a chest), then
         * the equip effect points the weapon slot at it. Equipped weapons
         * stay in the inventory per spec.
         */
        public static final Action EQUIP = new CompositeAction(
                        "equip",
                        List.of(new EnsureInInventoryEffect(),
                                        new EquipWeaponEffect()));

        /**
         * EQUIP_ARMOR — equips armor into the armor slot. Equip-from-ground supported.
         */
        public static final Action EQUIP_ARMOR = new CompositeAction(
                        "equip",
                        List.of(new EnsureInInventoryEffect(),
                                        new EquipArmorEffect()));

        /**
         * EQUIP_RING — equips a ring into the ring slot. Equip-from-ground supported.
         */
        public static final Action EQUIP_RING = new CompositeAction(
                        "equip",
                        List.of(new EnsureInInventoryEffect(),
                                        new EquipRingEffect()));

        /** OPEN — opens a chest (consuming a matching key if locked). */
        public static final Action OPEN_CHEST = new CompositeAction(
                        "open",
                        List.of(new OpenChestEffect()));

        /**
         * READ (shadow clone scroll) — spawns a clone, then consumes the
         * scroll from inventory. Scrolls cannot be read off the ground per
         * spec, so this uses inventory-only removal.
         */
        public static final Action READ_SHADOW_SCROLL = new CompositeAction(
                        "read",
                        List.of(new SpawnCloneEffect(),
                                        new RemoveFromInventoryEffect()));

        /** UNEQUIP — clears an equip slot and reverts its stat bonus. */
        public static final Action UNEQUIP = new CompositeAction(
                        "unequip",
                        List.of(new UnequipEffect()));

        /**
         * DISCARD — permanently removes an inventory item (reverting any equip bonus).
         */
        public static final Action DISCARD = new CompositeAction(
                        "discard",
                        List.of(new DiscardEffect()));

        /**
         * DRINK_SPEED_POTION — gives the hero a temporary speed boost.
         * Used by potion_green. Blocked if a speed boost is already active.
         */
        public static final Action DRINK_SPEED_POTION = new CompositeAction(
                        "drink",
                        List.of(new SpeedBoostEffect(),
                                        new RemoveItemFromAnywhereEffect()));

        /** Hero melee/ranged attack toward a click position. */
        public static final Action HERO_ATTACK = new CompositeAction(
                        "attack",
                        List.of(new AttackEffect()));

        /** SEARCH — reveals a hidden item in a searchable location, if any. */
        public static final Action SEARCH = new CompositeAction(
                        "search",
                        List.of(new SearchEffect()));

        public static final Action READ_FINISH_SCROLL = new CompositeAction(
                        "read",
                        List.of(
                                        new FinishGameEffect(),
                                        new RemoveFromInventoryEffect()));

        private Actions() {
        }
}