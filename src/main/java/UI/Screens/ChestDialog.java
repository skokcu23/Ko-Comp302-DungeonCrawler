package UI.Screens;

import domain.action.ActionContext;
import domain.character.Hero;
import domain.gameobjects.Chest;
import domain.gameobjects.Item;
import domain.world.World;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChestDialog extends JDialog {

    private static final int SLOT_SIZE = 48;
    private static final int COLS = 4;

    private final Chest chest;
    private final Hero hero;
    private final World world;
    private JPanel gridPanel;

    public ChestDialog(JFrame parent, Chest chest, Hero hero, World world) {
        super(parent, "Chest", true); // modal — game stays paused while open
        this.chest = chest;
        this.hero = hero;
        this.world = world;

        setLayout(new BorderLayout(8, 8));
        setBackground(new Color(30, 30, 40));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Title
        JLabel title = new JLabel("CHEST CONTENTS", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 16));
        title.setForeground(new Color(220, 200, 130));
        title.setOpaque(false);
        add(title, BorderLayout.NORTH);

        // Grid of item slots
        gridPanel = new JPanel();
        gridPanel.setOpaque(false);
        gridPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 4));
        add(gridPanel, BorderLayout.CENTER);

        // Close button
        JButton closeBtn = new JButton("Close");
        closeBtn.setFont(new Font("Monospaced", Font.BOLD, 12));
        closeBtn.setBackground(new Color(60, 60, 75));
        closeBtn.setForeground(new Color(220, 215, 200));
        closeBtn.setFocusPainted(false);
        closeBtn.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 120), 1));
        closeBtn.setOpaque(true);
        closeBtn.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setOpaque(false);
        south.add(closeBtn);
        add(south, BorderLayout.SOUTH);

        refreshGrid();
        pack();
        setLocationRelativeTo(parent);
        getContentPane().setBackground(new Color(30, 30, 40));
    }

    private void refreshGrid() {
        gridPanel.removeAll();
        List<Item> items = chest.getItems();

        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            gridPanel.add(makeSlot(item));
        }

        // Fill remaining slots up to at least one row
        int minSlots = Math.max(COLS, items.size());
        for (int i = items.size(); i < minSlots; i++) {
            gridPanel.add(makeEmptySlot());
        }

        gridPanel.revalidate();
        gridPanel.repaint();
        pack();
    }

    private JPanel makeSlot(Item item) {
        JPanel slot = new JPanel(new BorderLayout());
        slot.setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));
        slot.setBackground(new Color(55, 50, 70));
        slot.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 130), 1));
        slot.setToolTipText(item.getName());

        // Item indicator (colored circle, same style as inventory HUD)
        JPanel icon = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(80, 200, 100));
                int m = 6;
                g.fillOval(m, m, getWidth() - m * 2, getHeight() - m * 2);
            }
        };
        icon.setOpaque(false);
        slot.add(icon, BorderLayout.CENTER);

        // Item name label at bottom
        JLabel nameLabel = new JLabel(item.getName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Monospaced", Font.PLAIN, 8));
        nameLabel.setForeground(new Color(200, 200, 200));
        slot.add(nameLabel, BorderLayout.SOUTH);

        // Right-click or click → Take item into inventory
        slot.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                tryTakeItem(item);
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                slot.setBackground(new Color(75, 70, 95));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                slot.setBackground(new Color(55, 50, 70));
            }
        });

        return slot;
    }

    private JPanel makeEmptySlot() {
        JPanel slot = new JPanel();
        slot.setPreferredSize(new Dimension(SLOT_SIZE, SLOT_SIZE));
        slot.setBackground(new Color(40, 38, 52));
        slot.setBorder(BorderFactory.createLineBorder(new Color(70, 70, 90), 1));
        return slot;
    }

    private void tryTakeItem(Item item) {
        if (hero.getInventory().isFull()) {
            JOptionPane.showMessageDialog(this,
                    "Inventory is full!", "Can't Take",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        hero.getInventory().addItem(item);
        chest.getItems().remove(item);
        refreshGrid();

        // If chest is empty, remove it from the map
        if (chest.getItems().isEmpty()) {
            world.removeMapObject(chest.getTileX(), chest.getTileY());
            dispose(); // close dialog when chest emptied
        }
    }
}