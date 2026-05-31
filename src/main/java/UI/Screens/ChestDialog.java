package UI.Screens;

import controller.GameManager;
import domain.action.ActionContext;
import domain.action.Actions;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.Item;
import domain.world.World;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import UI.registeries.SpriteRegistry;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * Modal dialog showing the contents of an opened chest. Each item is a
 * clickable slot that opens the standard action menu — same pipeline as
 * picking items off the ground. No direct state mutation; all changes
 * go through Actions, and the dialog just re-reads the chest after each.
 */
public class ChestDialog extends JDialog {

    private static final int SLOT_SIZE = 72;
    private static final int COLS = 4;

    private static final Color BG = new Color(28, 24, 30);
    private static final Color PANEL_BG = new Color(40, 34, 40);
    private static final Color SLOT_BG = new Color(58, 48, 54);
    private static final Color SLOT_BORDER = new Color(110, 92, 80);
    private static final Color SLOT_HOVER = new Color(78, 66, 72);
    private static final Color TEXT = new Color(225, 218, 205);
    private static final Color ACCENT = new Color(200, 160, 70);

    private final Chest chest;
    private final Hero hero;
    private final World world;
    private final ActionMenuPresenter actionMenu;
    private final JPanel gridPanel;

    public ChestDialog(JFrame parent, Chest chest, GameManager gameManager) {
        super(parent, "Chest", true);
        this.chest = chest;
        this.hero = gameManager.getPlayManager().getHero();
        this.world = gameManager.getPlayManager();
        this.actionMenu = new ActionMenuPresenter(hero, world, this::refresh);

        setUndecorated(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 2),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        root.add(buildHeader(), BorderLayout.NORTH);
        gridPanel = new JPanel();
        gridPanel.setBackground(PANEL_BG);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(gridPanel, BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setContentPane(root);
        refresh();
        pack();
        setLocationRelativeTo(parent);
    }

    private JLabel buildHeader() {
        JLabel header = new JLabel("✦  TREASURE CHEST  ✦", SwingConstants.CENTER);
        header.setFont(new Font("Monospaced", Font.BOLD, 18));
        header.setForeground(ACCENT);
        return header;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(BG);

        JButton close = new JButton("Close");
        close.setFont(new Font("Monospaced", Font.BOLD, 13));
        close.setBackground(new Color(60, 60, 75));
        close.setForeground(TEXT);
        close.setFocusPainted(false);
        close.setBorder(BorderFactory.createLineBorder(new Color(90, 90, 110), 1));
        close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        close.addActionListener(e -> dispose());

        footer.add(close);
        return footer;
    }

    /**
     * Rebuilds the item grid from the chest's current contents. Called
     * after each action. Closes the dialog when the chest is empty.
     */
    private void refresh() {
        if (chest.getItems().isEmpty()) {
            dispose();
            return;
        }
        int count = chest.getItems().size();
        int rows = Math.max(1, (int) Math.ceil(count / (double) COLS));
        gridPanel.setLayout(new GridLayout(rows, COLS, 6, 6));
        gridPanel.removeAll();
        for (Item item : chest.getItems()) {
            gridPanel.add(buildItemSlot(item));
        }
        // Pad with empty slots so the grid stays rectangular.
        int pad = rows * COLS - count;
        for (int i = 0; i < pad; i++) {
            gridPanel.add(buildEmptySlot());
        }
        gridPanel.revalidate();
        gridPanel.repaint();
        pack();
    }

    private JPanel buildItemSlot(Item item) {
        JPanel slot = slotBase();

        BufferedImage sprite = SpriteRegistry.spriteFor(item.getType());
        JLabel preview = new JLabel("", SwingConstants.CENTER);
        if (sprite != null) {
            preview.setIcon(new javax.swing.ImageIcon(
                    sprite.getScaledInstance(44, 44, java.awt.Image.SCALE_FAST)));
        } else {
            preview.setText(item.getType().substring(0, 1).toUpperCase());
            preview.setFont(new Font("Monospaced", Font.BOLD, 22));
            preview.setForeground(TEXT);
        }
        slot.add(preview, BorderLayout.CENTER);

        JLabel name = new JLabel(item.getName(), SwingConstants.CENTER);
        name.setFont(new Font("Monospaced", Font.PLAIN, 9));
        name.setForeground(new Color(180, 172, 160));
        slot.add(name, BorderLayout.SOUTH);

        slot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        slot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                slot.setBackground(SLOT_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                slot.setBackground(SLOT_BG);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    actionMenu.show(slot, e.getX(), e.getY(), item, item.getInteractions());
                } else {
                    ActionContext ctx = new ActionContext(item, hero, world);
                    if (Actions.TAKE.canExecute(ctx)) {
                        Actions.TAKE.execute(ctx);
                        refresh();
                    }
                }
            }
        });
        return slot;
    }

    private JPanel buildEmptySlot() {
        JPanel slot = slotBase();
        slot.setBackground(new Color(46, 40, 46));
        return slot;
    }

    private JPanel slotBase() {
        JPanel slot = new JPanel(new BorderLayout());
        slot.setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));
        slot.setBackground(SLOT_BG);
        slot.setBorder(BorderFactory.createLineBorder(SLOT_BORDER, 1));
        return slot;
    }
}