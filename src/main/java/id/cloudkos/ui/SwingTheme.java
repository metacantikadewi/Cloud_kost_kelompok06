package id.cloudkos.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;

/** Warna, tipografi, dan komponen bersama untuk tampilan Swing Cloud Kos. */
final class SwingTheme {
    static final Color IVORY = new Color(255, 248, 245);
    static final Color PAPER = new Color(255, 254, 253);
    static final Color SAGE = new Color(160, 83, 124);
    static final Color SAGE_DARK = new Color(78, 56, 82);
    static final Color SIDEBAR = new Color(250, 232, 241);
    static final Color NAV_BUTTON = new Color(255, 246, 249);
    static final Color TEXT = new Color(55, 43, 58);
    static final Color MUTED = new Color(103, 87, 105);
    static final Color BORDER = new Color(235, 216, 228);
    static final Color LAVENDER = new Color(241, 231, 248);
    static final Color PEACH = new Color(255, 235, 222);
    static final Color MINT = new Color(231, 244, 235);
    static final Color BLUSH = new Color(250, 231, 239);
    static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    static final Font TITLE = new Font("Segoe UI", Font.BOLD, 25);
    static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(18, 20, 18, 20));

    private SwingTheme() {
    }

    static void install() {
        UIManager.put("Panel.background", IVORY);
        UIManager.put("OptionPane.background", PAPER);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("Label.font", BODY);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TextField.font", BODY);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Table.font", BODY);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("TableHeader.font", BODY_BOLD);
        UIManager.put("Table.rowHeight", 30);
    }

    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        styleFlatButton(
                button,
                primary ? SAGE : new Color(247, 229, 238),
                primary ? Color.WHITE : SAGE_DARK);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        return button;
    }

    static void styleFlatButton(JButton button, Color background, Color foreground) {
        button.setUI(new BasicButtonUI());
        button.setFont(BODY_BOLD);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }
}
