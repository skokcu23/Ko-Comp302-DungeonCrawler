package UI.Screens;

import domain.action.Action;
import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.GameObject;
import domain.world.Targetable;
import domain.world.World;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.border.EmptyBorder;

import UI.registeries.SpriteRegistry;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Builds the popup action menu for a clicked target. Used by both the
 * main play screen and the chest dialog so they share one menu look,
 * one labeling convention, and one action-execution path.
 *
 * The presenter is stateless. Each show(...) call rebuilds the menu
 * fresh, reflecting the current canApply state of each action.
 *
 * Visual design: dark dungeon palette matching the HUD. A title row
 * shows the target's name (with its sprite). Each action is a custom
 * row with hover highlight; disabled actions are dimmed and show their
 * hint inline. Built from JPanels inside a borderless JPopupMenu rather
 * than default JMenuItems, so the styling isn't fighting the system
 * look-and-feel.
 */
public final class ActionMenuPresenter {

    // ─── Palette (matches the HUD / chest dialog) ──────────────────────────
    private static final Color MENU_BG = new Color(28, 24, 30);
    private static final Color HEADER_BG = new Color(40, 34, 40);
    private static final Color ROW_BG = new Color(40, 34, 40);
    private static final Color ROW_HOVER = new Color(70, 58, 50);
    private static final Color ROW_DISABLED = new Color(34, 30, 34);
    private static final Color ACCENT = new Color(210, 170, 75);
    private static final Color TEXT = new Color(228, 220, 205);
    private static final Color TEXT_DIM = new Color(130, 120, 110);
    private static final Color BORDER = new Color(110, 92, 70);

    private static final int ROW_HEIGHT = 34;
    private static final int MENU_WIDTH = 220;
    private static final int ICON_SIZE = 22;

    private final Hero hero;
    private final World world;
    private final Runnable afterAction;

    public ActionMenuPresenter(Hero hero, World world, Runnable afterAction) {
        this.hero = hero;
        this.world = world;
        this.afterAction = afterAction;
    }

    /**
     * Shows the action menu for a target at position (x, y), anchored to
     * the given component.
     */
    public void show(JComponent parent, int x, int y,
            Targetable target, List<Action> actions) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(BorderFactory.createLineBorder(ACCENT, 2));
        menu.setBackground(MENU_BG);

        JPanel content = new JPanel();
        content.setLayout(new javax.swing.BoxLayout(content, javax.swing.BoxLayout.Y_AXIS));
        content.setBackground(MENU_BG);

        content.add(buildHeader(target));
        for (Action action : actions) {
            content.add(buildActionRow(menu, action, target));
        }

        menu.add(content);
        menu.show(parent, x, y);
    }

    // ─── Header row (target name + sprite) ─────────────────────────────────

    private JPanel buildHeader(Targetable target) {
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                new EmptyBorder(7, 10, 7, 10)));
        header.setMaximumSize(new Dimension(MENU_WIDTH, ROW_HEIGHT + 4));
        header.setPreferredSize(new Dimension(MENU_WIDTH, ROW_HEIGHT + 4));

        String name = (target instanceof GameObject go) ? go.getName() : "Object";
        JLabel title = new JLabel(name.toUpperCase());
        title.setFont(new Font("Monospaced", Font.BOLD, 13));
        title.setForeground(ACCENT);
        header.add(title, BorderLayout.CENTER);

        BufferedImage sprite = spriteFor(target);
        if (sprite != null) {
            header.add(iconLabel(sprite), BorderLayout.WEST);
        }
        return header;
    }

    // ─── Action rows ───────────────────────────────────────────────────────

    private JPanel buildActionRow(JPopupMenu menu, Action action, Targetable target) {
        ActionContext ctx = new ActionContext(target, hero, world);
        boolean enabled = action.canExecute(ctx);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(enabled ? ROW_BG : ROW_DISABLED);
        row.setBorder(new EmptyBorder(0, 12, 0, 12));
        row.setMaximumSize(new Dimension(MENU_WIDTH, ROW_HEIGHT));
        row.setPreferredSize(new Dimension(MENU_WIDTH, ROW_HEIGHT));

        JLabel label = new JLabel(buildLabel(action, target, enabled));
        label.setFont(new Font("Monospaced", enabled ? Font.BOLD : Font.PLAIN, 12));
        label.setForeground(enabled ? TEXT : TEXT_DIM);
        row.add(label, BorderLayout.CENTER);

        // A small chevron on the right hints "clickable".
        if (enabled) {
            JLabel chevron = new JLabel("▸");
            chevron.setFont(new Font("Monospaced", Font.BOLD, 13));
            chevron.setForeground(ACCENT);
            row.add(chevron, BorderLayout.EAST);
        }

        if (enabled) {
            row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    row.setBackground(ROW_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    row.setBackground(ROW_BG);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    action.execute(ctx);
                    menu.setVisible(false);
                    afterAction.run();
                }
            });
        }
        return row;
    }

    // ─── Labels ──────────────────────────────────────────────────────────

    /**
     * The verb, capitalized for display. Locked chests whose "open" is
     * disabled get a "(key needed)" hint appended so the player
     * understands why it won't open.
     */
    private String buildLabel(Action action, Targetable target, boolean enabled) {
        String verb = capitalize(action.getActionName());
        if (!enabled
                && target instanceof Chest chest
                && chest.isLocked()
                && action.getActionName().equals("open")) {
            return verb + "  (key needed)";
        }
        return verb;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty())
            return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ─── Sprite helpers ────────────────────────────────────────────────────

    private BufferedImage spriteFor(Targetable target) {
        if (target instanceof GameObject go) {
            return SpriteRegistry.spriteFor(go.getType());
        }
        return null;
    }

    private JLabel iconLabel(BufferedImage sprite) {
        Image scaled = sprite.getScaledInstance(ICON_SIZE, ICON_SIZE, Image.SCALE_FAST);
        JLabel icon = new JLabel(new ImageIcon(scaled));
        icon.setPreferredSize(new Dimension(ICON_SIZE, ICON_SIZE));
        return icon;
    }
}