package com.numismatica.util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;
import java.awt.*;

public final class Theme {

    // ── Palette ────────────────────────────────────────────────
    public static final Color BG_APP        = new Color(13, 13, 20);
    public static final Color BG_SIDEBAR    = new Color(18, 18, 28);
    public static final Color BG_PANEL      = new Color(22, 22, 34);
    public static final Color BG_CARD       = new Color(28, 28, 44);
    public static final Color BG_CARD_HOVER = new Color(34, 34, 54);
    public static final Color BG_INPUT      = new Color(32, 32, 50);
    public static final Color BG_INPUT_FOCUS= new Color(38, 38, 60);

    public static final Color GOLD          = new Color(212, 175, 55);
    public static final Color GOLD_LIGHT    = new Color(240, 210, 100);
    public static final Color GOLD_DIM      = new Color(140, 112, 28);

    public static final Color TEXT_PRIMARY  = new Color(235, 230, 215);
    public static final Color TEXT_SECONDARY= new Color(170, 163, 145);
    public static final Color TEXT_MUTED    = new Color(110, 105, 90);

    public static final Color SUCCESS       = new Color(56, 193, 114);
    public static final Color WARNING       = new Color(255, 185, 50);
    public static final Color DANGER        = new Color(235, 68, 68);
    public static final Color INFO          = new Color(70, 155, 255);

    public static final Color BORDER        = new Color(45, 45, 68);
    public static final Color BORDER_FOCUS  = new Color(212, 175, 55, 120);
    public static final Color SEPARATOR     = new Color(38, 38, 58);

    // ── Fonts ─────────────────────────────────────────────────
    public static Font bold(int sz)   { return new Font("Segoe UI", Font.BOLD,  sz); }
    public static Font plain(int sz)  { return new Font("Segoe UI", Font.PLAIN, sz); }
    public static Font italic(int sz) { return new Font("Segoe UI", Font.ITALIC, sz); }

    // ── Buttons ───────────────────────────────────────────────
    public static JButton btnPrimary(String text) {
        return styledBtn(text, GOLD, BG_APP, GOLD_LIGHT, BG_APP);
    }
    public static JButton btnDanger(String text) {
        return styledBtn(text, DANGER, Color.WHITE, new Color(255, 100, 100), Color.WHITE);
    }
    public static JButton btnSecondary(String text) {
        return styledBtn(text, BG_CARD, TEXT_PRIMARY, BG_CARD_HOVER, TEXT_PRIMARY);
    }
    public static JButton btnSuccess(String text) {
        return styledBtn(text, SUCCESS, BG_APP, new Color(80, 220, 140), BG_APP);
    }
    public static JButton btnGhost(String text) {
        JButton b = new JButton(text);
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setForeground(TEXT_SECONDARY); b.setFont(plain(13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { b.setForeground(GOLD); }
            public void mouseExited(java.awt.event.MouseEvent e)  { b.setForeground(TEXT_SECONDARY); }
        });
        return b;
    }

    private static JButton styledBtn(String text, Color bg, Color fg, Color hoverBg, Color hoverFg) {
        JButton b = new JButton(text) {
            private boolean hover = false;
            { addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hover=true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e)  { hover=false; repaint(); }
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                setForeground(hover ? hoverFg : fg);
                super.paintComponent(g);
            }
        };
        b.setFont(bold(13)); b.setFocusPainted(false);
        b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setForeground(fg);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        return b;
    }

    // ── Inputs ────────────────────────────────────────────────
    public static JTextField input(String placeholder) {
        JTextField tf = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    g2.setColor(TEXT_MUTED); g2.setFont(italic(13));
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, 12, (getHeight()+fm.getAscent()-fm.getDescent())/2);
                }
            }
            @Override public boolean isOpaque() { return false; }
        };
        styleInput(tf);
        return tf;
    }

    public static JPasswordField passwordInput() {
        JPasswordField pf = new JPasswordField() {
            @Override public boolean isOpaque() { return false; }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground()); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                super.paintComponent(g);
            }
        };
        styleInput(pf);
        return pf;
    }

    public static JTextArea textArea() {
        JTextArea ta = new JTextArea();
        ta.setBackground(BG_INPUT); ta.setForeground(TEXT_PRIMARY);
        ta.setCaretColor(GOLD); ta.setFont(plain(13));
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8,12,8,12)));
        return ta;
    }

    private static void styleInput(JTextComponent tf) {
        tf.setBackground(BG_INPUT); tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(GOLD); tf.setFont(plain(13));
        tf.setOpaque(false);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9,12,9,12)));
        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                tf.setBackground(BG_INPUT_FOCUS);
                ((JComponent)tf).setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_FOCUS, 1),
                        BorderFactory.createEmptyBorder(9,12,9,12)));
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                tf.setBackground(BG_INPUT);
                ((JComponent)tf).setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(9,12,9,12)));
            }
        });
    }

    @SuppressWarnings("unchecked")
    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        cb.setBackground(BG_INPUT); cb.setForeground(TEXT_PRIMARY);
        cb.setFont(plain(13));
        cb.setBorder(BorderFactory.createLineBorder(BORDER));
        cb.setFocusable(false);
        return cb;
    }

    // ── Labels ────────────────────────────────────────────────
    public static JLabel label(String t, Color c, int sz, int style) {
        JLabel l = new JLabel(t);
        l.setForeground(c); l.setFont(new Font("Segoe UI", style, sz));
        return l;
    }
    public static JLabel title(String t)    { return label(t, GOLD, 20, Font.BOLD); }
    public static JLabel subtitle(String t) { return label(t, TEXT_SECONDARY, 12, Font.PLAIN); }

    // ── Badge ─────────────────────────────────────────────────
    public static JLabel badge(String text, Color color) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(), 25));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(), 100));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        l.setForeground(color); l.setFont(bold(10));
        l.setBorder(BorderFactory.createEmptyBorder(3,9,3,9));
        l.setOpaque(false);
        return l;
    }

    // ── Panels ────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16,20,16,20)));
        return p;
    }

    public static JPanel panel(Color bg) {
        JPanel p = new JPanel(); p.setBackground(bg); return p;
    }

    // ── Scroll ────────────────────────────────────────────────
    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(null);
        sp.getViewport().setBackground(BG_PANEL);
        sp.getVerticalScrollBar().setUnitIncrement(14);
        styleScrollBar(sp.getVerticalScrollBar());
        styleScrollBar(sp.getHorizontalScrollBar());
        return sp;
    }

    private static void styleScrollBar(JScrollBar sb) {
        sb.setBackground(BG_PANEL);
        sb.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(60,60,90);
                trackColor = BG_PANEL;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroBtn(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroBtn(); }
            private JButton zeroBtn() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
        });
    }

    // ── Separator ─────────────────────────────────────────────
    public static JSeparator separator() {
        JSeparator s = new JSeparator();
        s.setForeground(SEPARATOR); s.setBackground(SEPARATOR);
        return s;
    }

    // ── Apply global defaults ─────────────────────────────────
    public static void apply() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        UIManager.put("Panel.background",           BG_PANEL);
        UIManager.put("OptionPane.background",      BG_CARD);
        UIManager.put("OptionPane.messageForeground",TEXT_PRIMARY);
        UIManager.put("Button.background",          GOLD);
        UIManager.put("Button.foreground",          BG_APP);
        UIManager.put("TextField.background",       BG_INPUT);
        UIManager.put("TextField.foreground",       TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",  GOLD);
        UIManager.put("TextArea.background",        BG_INPUT);
        UIManager.put("TextArea.foreground",        TEXT_PRIMARY);
        UIManager.put("ScrollPane.background",      BG_PANEL);
        UIManager.put("Viewport.background",        BG_PANEL);
        UIManager.put("Table.background",           BG_CARD);
        UIManager.put("Table.foreground",           TEXT_PRIMARY);
        UIManager.put("Table.gridColor",            BORDER);
        UIManager.put("TableHeader.background",     BG_SIDEBAR);
        UIManager.put("TableHeader.foreground",     GOLD);
        UIManager.put("ComboBox.background",        BG_INPUT);
        UIManager.put("ComboBox.foreground",        TEXT_PRIMARY);
        UIManager.put("Label.foreground",           TEXT_PRIMARY);
        UIManager.put("TabbedPane.background",      BG_CARD);
        UIManager.put("TabbedPane.foreground",      TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected",        BG_PANEL);
        UIManager.put("Dialog.background",          BG_CARD);
        UIManager.put("PasswordField.background",   BG_INPUT);
        UIManager.put("PasswordField.foreground",   TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground", GOLD);
    }
}
