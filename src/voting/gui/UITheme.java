package voting.gui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * UITheme provides consistent colors, fonts, and styling across all GUI screens.
 *
 * OOP Concepts Demonstrated:
 * - Static members (utility class, all methods/constants are static)
 * - Encapsulation (theme values in one place)
 */
public class UITheme {

    // ─── COLOR PALETTE ───
    public static final Color PRIMARY       = new Color(21, 67, 115);    // Deep blue
    public static final Color PRIMARY_LIGHT = new Color(41, 128, 185);   // Medium blue
    public static final Color ACCENT        = new Color(39, 174, 96);    // Green (success/vote)
    public static final Color DANGER        = new Color(192, 57, 43);    // Red (error/warning)
    public static final Color WARNING       = new Color(243, 156, 18);   // Orange (caution)
    public static final Color BG            = new Color(245, 247, 250);  // Light gray background
    public static final Color CARD_BG       = Color.WHITE;
    public static final Color TEXT_DARK     = new Color(30, 39, 46);
    public static final Color TEXT_MUTED    = new Color(99, 110, 114);
    public static final Color BORDER        = new Color(189, 195, 199);
    public static final Color BLOCKCHAIN_BG = new Color(15, 20, 35);    // Dark for blockchain viewer
    public static final Color HASH_COLOR    = new Color(46, 213, 115);  // Green for hash display
    public static final Color GOLD          = new Color(243, 156, 18);

    // ─── FONTS ───
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO      = new Font("Courier New", Font.PLAIN, 12);
    public static final Font FONT_BUTTON    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_INPUT     = new Font("Segoe UI", Font.PLAIN, 14);

    // ─── SIZES ───
    public static final int PADDING         = 16;
    public static final int BUTTON_HEIGHT   = 40;
    public static final int FIELD_HEIGHT    = 36;

    // Private constructor: prevent instantiation
    private UITheme() {}

    /**
     * Creates a styled primary button (blue)
     */
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(PRIMARY_LIGHT);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, BUTTON_HEIGHT));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return btn;
    }

    /**
     * Creates a styled success button (green)
     */
    public static JButton successButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(ACCENT);
        return btn;
    }

    /**
     * Creates a styled danger button (red)
     */
    public static JButton dangerButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(DANGER);
        return btn;
    }

    /**
     * Creates a styled warning button (orange)
     */
    public static JButton warningButton(String text) {
        JButton btn = primaryButton(text);
        btn.setBackground(WARNING);
        btn.setForeground(Color.WHITE);
        return btn;
    }

    /**
     * Styles a JTextField with consistent look
     */
    public static JTextField styledField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(FONT_INPUT);
        field.setPreferredSize(new Dimension(250, FIELD_HEIGHT));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    /**
     * Styles a JPasswordField
     */
    public static JPasswordField styledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(FONT_INPUT);
        field.setPreferredSize(new Dimension(250, FIELD_HEIGHT));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    /**
     * Creates a card panel (white, rounded-border panel)
     */
    public static JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING)
        ));
        return panel;
    }

    /**
     * Creates a header panel with blue background
     */
    public static JPanel headerPanel(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(FONT_SMALL);
        subLabel.setForeground(new Color(200, 220, 255));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subLabel);
        header.add(textPanel, BorderLayout.CENTER);

        return header;
    }

    /**
     * Creates a styled label
     */
    public static JLabel styledLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /**
     * Applies the system's native look-and-feel.
     * Called once at application startup.
     */
    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default Swing look-and-feel
            System.err.println("Could not apply system look-and-feel: " + e.getMessage());
        }
    }

    /**
     * Displays an error dialog with consistent styling
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Displays a success dialog
     */
    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a yes/no confirmation dialog
     */
    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
