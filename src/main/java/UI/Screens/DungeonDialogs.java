package UI.Screens;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Dungeon-themed modal dialogs to replace JOptionPane on the design
 * screen. Same palette as the action menu and chest dialog so the whole
 * app feels coherent.
 *
 * All methods are modal and block until dismissed. Return values mirror
 * JOptionPane conventions: null/false on cancel.
 */
public final class DungeonDialogs {

    private static final Color BG = new Color(28, 24, 30);
    private static final Color PANEL_BG = new Color(40, 34, 40);
    private static final Color ACCENT = new Color(210, 170, 75);
    private static final Color TEXT = new Color(228, 220, 205);
    private static final Color FIELD_BG = new Color(54, 46, 52);
    private static final Color BORDER = new Color(110, 92, 70);

    private static final Font TITLE_FONT = new Font("Monospaced", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("Monospaced", Font.PLAIN, 13);

    private DungeonDialogs() {
    }

    /**
     * Text-input prompt. Returns the trimmed text, or null if cancelled
     * or left empty.
     */
    public static String prompt(JComponent owner, String title, String message) {
        JDialog dialog = baseDialog(owner, title);
        String[] result = { null };

        JTextField field = new JTextField();
        field.setFont(BODY_FONT);
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(6, 8, 6, 8)));

        JPanel body = bodyPanel(message);
        body.add(field, BorderLayout.SOUTH);

        Runnable confirm = () -> {
            String text = field.getText().trim();
            result[0] = text.isEmpty() ? null : text;
            dialog.dispose();
        };

        // Enter confirms, Escape cancels.
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    confirm.run();
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE)
                    dialog.dispose();
            }
        });

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(buttonRow(dialog,
                btn("Confirm", ACCENT, confirm),
                btn("Cancel", new Color(80, 70, 75), dialog::dispose)),
                BorderLayout.SOUTH);

        show(dialog, owner);
        SwingUtilities.invokeLater(field::requestFocusInWindow);
        return result[0];
    }

    /**
     * Pick one option from a list. Returns the chosen value, or null if
     * cancelled.
     */
    public static String choose(JComponent owner, String title, String message,
            List<String> options) {
        JDialog dialog = baseDialog(owner, title);
        String[] result = { null };

        JComboBox<String> combo = new JComboBox<>(options.toArray(new String[0]));
        combo.setFont(BODY_FONT);
        combo.setBackground(FIELD_BG);
        combo.setForeground(TEXT);

        JPanel body = bodyPanel(message);
        body.add(combo, BorderLayout.SOUTH);

        Runnable confirm = () -> {
            result[0] = (String) combo.getSelectedItem();
            dialog.dispose();
        };

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(buttonRow(dialog,
                btn("Load", ACCENT, confirm),
                btn("Cancel", new Color(80, 70, 75), dialog::dispose)),
                BorderLayout.SOUTH);

        show(dialog, owner);
        return result[0];
    }

    /** Yes/No confirmation. Returns true only if confirmed. */
    public static boolean confirm(JComponent owner, String title, String message) {
        JDialog dialog = baseDialog(owner, title);
        boolean[] result = { false };

        dialog.add(bodyPanel(message), BorderLayout.CENTER);
        dialog.add(buttonRow(dialog,
                btn("Yes", new Color(180, 70, 60), () -> {
                    result[0] = true;
                    dialog.dispose();
                }),
                btn("No", new Color(80, 70, 75), dialog::dispose)),
                BorderLayout.SOUTH);

        show(dialog, owner);
        return result[0];
    }

    /** Informational message with a single dismiss button. */
    public static void info(JComponent owner, String title, String message) {
        JDialog dialog = baseDialog(owner, title);
        dialog.add(bodyPanel(message), BorderLayout.CENTER);
        dialog.add(buttonRow(dialog,
                btn("OK", ACCENT, dialog::dispose)),
                BorderLayout.SOUTH);
        show(dialog, owner);
    }

    // ─── Building blocks ───────────────────────────────────────────────────

    private static JDialog baseDialog(JComponent owner, String title) {
        Window parent = SwingUtilities.getWindowAncestor(owner);
        JDialog dialog = new JDialog((java.awt.Frame) (parent instanceof java.awt.Frame ? parent : null),
                title, true);
        dialog.setUndecorated(true);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(BG);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT, 2),
                new EmptyBorder(14, 18, 14, 18)));

        JLabel header = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
        header.setFont(TITLE_FONT);
        header.setForeground(ACCENT);
        root.add(header, BorderLayout.NORTH);

        dialog.setContentPane(root);
        return dialog;
    }

    private static JPanel bodyPanel(String message) {
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setBackground(BG);
        JLabel msg = new JLabel(message, SwingConstants.CENTER);
        msg.setFont(BODY_FONT);
        msg.setForeground(TEXT);
        body.add(msg, BorderLayout.NORTH);
        return body;
    }

    private static JPanel buttonRow(JDialog dialog, JButton... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row.setBackground(BG);
        for (JButton b : buttons)
            row.add(b);
        return row;
    }

    private static JButton btn(String label, Color color, Runnable action) {
        JButton b = new JButton(label);
        b.setFont(new Font("Monospaced", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                new EmptyBorder(6, 16, 6, 16)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    private static void show(JDialog dialog, JComponent owner) {
        dialog.setMinimumSize(new Dimension(320, 0));
        dialog.pack();
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(owner));
        dialog.setVisible(true);
    }
}