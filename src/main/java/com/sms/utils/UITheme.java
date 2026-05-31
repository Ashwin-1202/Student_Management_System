package com.sms.utils;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Centralized UI theme — colors, fonts, factory methods for reusable components.
 */
public class UITheme {

    // ── Color Palette ─────────────────────────────────────────────────────────
    public static final Color PRIMARY       = new Color(37,  99, 235);   // Blue
    public static final Color PRIMARY_DARK  = new Color(29,  78, 216);
    public static final Color PRIMARY_LIGHT = new Color(219, 234, 254);
    public static final Color ACCENT        = new Color(16,  185, 129);  // Green
    public static final Color DANGER        = new Color(239,  68,  68);  // Red
    public static final Color WARNING       = new Color(245, 158,  11);  // Amber
    public static final Color INFO          = new Color(59,  130, 246);

    public static final Color BG            = new Color(243, 244, 246);  // Light grey page
    public static final Color SIDEBAR_BG    = new Color(15,  23,  42);   // Navy sidebar
    public static final Color SIDEBAR_TEXT  = new Color(203, 213, 225);
    public static final Color SIDEBAR_HOVER = new Color(30,  41,  59);
    public static final Color SIDEBAR_ACTIVE= new Color(37,  99, 235);

    public static final Color CARD_BG       = Color.WHITE;
    public static final Color FIELD_BG      = Color.WHITE;
    public static final Color TABLE_HEADER  = new Color(30,  41,  59);
    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);
    public static final Color BORDER        = new Color(226, 232, 240);
    public static final Color TEXT_PRIMARY  = new Color(15,  23,  42);
    public static final Color TEXT_MUTED    = new Color(100, 116, 139);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO      = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_LABEL     = new Font("Segoe UI", Font.BOLD,  12);

    // ── Rounded card border ───────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    // ── Factory: styled JButton ───────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? PRIMARY_DARK :
                            getModel().isRollover() ? PRIMARY_DARK : PRIMARY);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleButton(btn, Color.WHITE, PRIMARY);
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(185,28,28) :
                            getModel().isRollover() ? new Color(220,38,38) : DANGER);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleButton(btn, Color.WHITE, DANGER);
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        styleButton(btn, TEXT_PRIMARY, BORDER);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 18, 8, 18)
        ));
        return btn;
    }

    private static void styleButton(JButton btn, Color fg, Color bg) {
        btn.setForeground(fg);
        btn.setFont(FONT_LABEL);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
    }

    // ── Factory: styled JTextField ────────────────────────────────────────────
    public static JTextField styledField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(FONT_BODY);
        tf.setBackground(FIELD_BG);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return tf;
    }

    // ── Factory: styled JComboBox ─────────────────────────────────────────────
    public static <T> JComboBox<T> styledCombo() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setFont(FONT_BODY);
        cb.setBackground(FIELD_BG);
        cb.setForeground(TEXT_PRIMARY);
        return cb;
    }

    // ── Factory: section heading label ────────────────────────────────────────
    public static JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY));
        return lbl;
    }

    // ── Factory: stats card panel ─────────────────────────────────────────────
    public static JPanel statsCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_SMALL);
        lblTitle.setForeground(TEXT_MUTED);

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblValue.setForeground(accent);

        // Accent strip on left
        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setPreferredSize(new Dimension(4, 0));

        card.add(strip,    BorderLayout.WEST);
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }

    // ── Table styling ─────────────────────────────────────────────────────────
    public static void styleTable(javax.swing.JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setBackground(CARD_BG);
        table.setGridColor(BORDER);

        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_LABEL);
        header.setPreferredSize(new Dimension(0, 42));
        header.setReorderingAllowed(false);
    }
}
