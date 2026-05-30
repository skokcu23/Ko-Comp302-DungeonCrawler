package UI.Screens;

import domain.action.Action;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.world.Targetable;
import domain.world.World;

import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Builds the popup action menu for a clicked target. Used by both the
 * main play screen and the chest dialog so they share one menu look,
 * one labeling convention, and one action-execution path.
 *
 * The presenter is stateless. Each show(...) call rebuilds the menu
 * fresh, reflecting the current canApply state of each action.
 */
public final class ActionMenuPresenter {

    private final Hero hero;
    private final World world;
    private final Runnable afterAction; // typically a repaint trigger

    public ActionMenuPresenter(Hero hero, World world, Runnable afterAction) {
        this.hero = hero;
        this.world = world;
        this.afterAction = afterAction;
    }

    /**
     * Shows the action menu for a target at screen position (x, y),
     * anchored to the given component (the menu uses it as its parent
     * for coordinate space).
     */
    public void show(JComponent parent, int x, int y,
            Targetable target, List<Action> actions) {
        JPopupMenu menu = new JPopupMenu();
        for (Action action : actions) {
            menu.add(buildMenuItem(action, target));
        }
        menu.show(parent, x, y);
    }

    private JMenuItem buildMenuItem(Action action, Targetable target) {
        ActionContext ctx = new ActionContext(target, hero, world);
        boolean enabled = action.canExecute(ctx);
        String label = buildLabel(action, target, enabled);

        JMenuItem item = new JMenuItem(label);
        item.setEnabled(enabled);
        item.addActionListener((ActionListener) e -> {
            action.execute(ctx);
            afterAction.run();
        });
        return item;
    }

    /**
     * Constructs the user-visible label. The base is "verb name" — e.g.
     * "take potion", "open chest". For locked chests with the "open"
     * action disabled, appends a "[key needed]" hint so the player
     * understands why they can't open it.
     */
    private String buildLabel(Action action, Targetable target, boolean enabled) {
        String label = action.getActionName();
        if (target instanceof GameObject go) {
            label = label + " " + go.getName();
        }
        if (!enabled
                && target instanceof Chest chest
                && chest.isLocked()
                && action.getActionName().equals("open")) {
            label = label + " [key needed]";
        }
        return label;
    }
}