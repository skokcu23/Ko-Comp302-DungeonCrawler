package Domain;

import java.util.List;

import Domain.Effects.AddToInventoryEffect;
import Domain.Effects.ConsumeStatBonusEffect;
import Domain.Effects.EquipWeaponEffect;
import Domain.Effects.RemoveFromInventoryEffect;
import Domain.Effects.RemoveFromMapEffect;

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
            List.of(new AddToInventoryEffect(),
                    new RemoveFromMapEffect()));

    public static final Action EAT = new CompositeAction(
            "eat",
            List.of(new ConsumeStatBonusEffect(),
                    new RemoveFromInventoryEffect()));

    public static final Action EQUIP = new CompositeAction(
            "equip",
            List.of(new EquipWeaponEffect()));

    // Other actions to be added as their effects become available:
    // DRINK, EQUIP, READ, OPEN, BREAK, SEARCH, DISCARD, USE-with-key.

    private Actions() {
        // Utility class — never instantiated.
    }
}