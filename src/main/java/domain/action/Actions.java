package domain.action;

import java.util.List;

import config.GameConfig;
import domain.action.effects.AddToInventoryEffect;
import domain.action.effects.AttackEffect;
import domain.action.effects.ConsumeStatBonusEffect;
import domain.action.effects.DiscardEffect;
import domain.action.effects.EnsureInInventoryEffect;
import domain.action.effects.EquipArmorEffect;
import domain.action.effects.EquipRingEffect;
import domain.action.effects.EquipWeaponEffect;
import domain.action.effects.OpenChestEffect;
import domain.action.effects.RemoveFromInventoryEffect;
import domain.action.effects.RemoveFromMapEffect;
import domain.action.effects.RemoveItemFromAnywhereEffect;
import domain.action.effects.RemoveItemFromWorldEffect;
import domain.action.effects.SpawnCloneEffect;
import domain.action.effects.UnequipEffect;

/**
 * Centralized constants for the standard action types. Each constant is
 * a single shared, stateless CompositeAction instance — actions hold no
 * per-invocation state, so sharing across all targets is safe.
 *
 * Items obtain actions by referencing these constants in GameObjectFactory:
 * item.addAction(Actions.TAKE);
 * item.addAction(Actions.EAT);
 */
public final class Actions {

        public static final Action TAKE = new CompositeAction(
                        "take",
                        List.of(
                                        new RemoveItemFromWorldEffect(),
                                        new AddToInventoryEffect()));
        public static final Action EAT = new CompositeAction(
                        "eat",
                        List.of(new ConsumeStatBonusEffect(),
                                        new RemoveItemFromAnywhereEffect()));

        /**
         * WEAR — equips armor or a ring. Uses the same ConsumeStatBonusEffect
         * pipeline as EAT: reads restoreStats from the Consumable and applies
         * them permanently to the hero, then removes the item from inventory.
         * Armor: +DEF. Ring: +STR or +MANA depending on factory config.
         */
        public static final Action WEAR = new CompositeAction(
                        "wear",
                        List.of(new ConsumeStatBonusEffect(),
                                        new RemoveItemFromAnywhereEffect()));

        public static final Action EQUIP = new CompositeAction(
                        "equip",
                        List.of(new EnsureInInventoryEffect(),
                                        new EquipWeaponEffect()));
        /**
         * EQUIP_ARMOR — equips an Armor piece into the armor slot.
         * Stays in inventory; replaces old armor and reverses its DEF bonus.
         */
        public static final Action EQUIP_ARMOR = new CompositeAction(
                        "equip",
                        List.of(new EnsureInInventoryEffect(),
                                        new EquipArmorEffect()));

        /**
         * EQUIP_RING — equips a Ring into the ring slot.
         * Stays in inventory; replaces old ring and reverses its STR bonus.
         */
        public static final Action EQUIP_RING = new CompositeAction(
                        "equip",
                        List.of(new EquipRingEffect()));
        /**
         * READ action for shadow clone scrolls specifically. Other scroll
         * types (fireball, freeze, etc.) would have their own READ_*
         * constants with different effect chains.
         *
         * Precondition (via RemoveFromInventoryEffect) requires the scroll
         * be in the hero's inventory — per spec, scrolls cannot be read
         * directly from the ground.
         */
        public static final Action OPEN_CHEST = new CompositeAction(
                        "open",
                        List.of(new OpenChestEffect()));
        public static final Action READ_SHADOW_SCROLL = new CompositeAction(
                        "read",
                        List.of(new SpawnCloneEffect(),
                                        new RemoveFromInventoryEffect()));

        public static final Action UNEQUIP = new CompositeAction(
                        "unequip",
                        List.of(new UnequipEffect()));

        public static final Action DISCARD = new CompositeAction(
                        "discard",
                        List.of(new DiscardEffect()));

        public static final Action HERO_ATTACK = new CompositeAction(
                        "attack",
                        List.of(new AttackEffect()));
        // Other actions to be added as their effects become available:
        // DRINK, EQUIP, READ, OPEN, BREAK, SEARCH, DISCARD, USE-with-key.

        private Actions() {
                // Utility class — never instantiated.
        }
}