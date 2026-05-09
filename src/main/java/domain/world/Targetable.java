package domain.world;

import java.util.ArrayList;
import java.util.List;

import domain.action.Action;

/**
 * Marker interface for anything that can be the target of an Action.
 *
 * Implementing classes include GameObject (items, obstacles, containers)
 * and Character (hero, enemies). The interface is intentionally empty —
 * its purpose is to unify the type hierarchy enough that ActionContext.target
 * can hold either kind of thing without resorting to Object.
 *
 * Effects that need to inspect their target's specific shape do so via
 * instanceof checks against GameObject or Character.
 */
public interface Targetable {
    // Intentionally empty. See class doc.
    final List<Action> actions = new ArrayList<>();

    public List<Action> getInteractions();

    public void addAction(Action action);
}