package domain.action;

import domain.world.Targetable;
import domain.world.World;
import domain.character.Character;

/**
 * The bundle of information passed to every Effect when an Action executes.
 * <p>
 * Bundles together:
 * - the target — the GameObject or Item the action is operating on
 * (the clicked map object, or the inventory item)
 * - the world — the mutable game world the effect acts against
 * - the source — the character invoking the action (currently always
 * the hero, but kept as a field so future enemy actions can reuse
 * the same plumbing)
 * <p>
 * The context is constructed once at action invocation time and passed
 * through the entire effect chain. Effects must not mutate the context
 * itself — only the world it points at.
 */

public class ActionContext {

    private final Targetable target;
    private final Character source;
    private final World world;
    private final double clickX;
    private final double clickY;

    public ActionContext(Targetable target, Character source, World world) {
        this(target, source, world, Double.NaN, Double.NaN);
    }

    public ActionContext(Targetable target, Character source, World world,
            double clickX, double clickY) {
        this.target = target;
        this.source = source;
        this.world = world;
        this.clickX = clickX;
        this.clickY = clickY;
    }

    public Targetable getTarget() {
        return target;
    }

    public Character getSource() {
        return source;
    }

    public World getWorld() {
        return world;
    }

    public double getClickX() {
        return clickX;
    }

    public double getClickY() {
        return clickY;
    }

    public boolean hasClickPosition() {
        return !Double.isNaN(clickX) && !Double.isNaN(clickY);
    }
}