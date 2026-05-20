package com.numismatica.ui;

import com.numismatica.dao.DataStore;
import com.numismatica.model.Usuario;
import com.numismatica.ui.panels.*;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AppWindow extends JFrame {

    private final CardLayout rootLayout = new CardLayout();
    private final JPanel     rootPanel  = new JPanel(rootLayout);

    // Main app panels
    private JPanel          sidebarPanel;
    private JPanel          contentPanel;
    private final CardLayout contentLayout = new CardLayout();
    private String           currentSection = "dashboard";

    // Nav buttons (kept for repaint)
    private JButton[] navButtons;
    private String[]  navSections;

    // Badges
    private JLabel ofertasBadge, mensajesBadge;

    // Section panels
    private DashboardPanel  dashPanel;
    private InventarioPanel invPanel;
    private VitrinaPanel    vitPanel;
    private OfertasPanel    offPanel;
    private AdminPanel      admPanel;

    public AppWindow() {
        setTitle("NuMisMática · Coleccionismo Numismático");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setPreferredSize(new Dimension(1280, 760));

        getContentPane().setBackground(Theme.BG_APP);
        setLayout(new BorderLayout());
        rootPanel.setBackground(Theme.BG_APP);
        add(rootPanel, BorderLayout.CENTER);

        rootPanel.add(new com.numismatica.ui.panels.LoginPanel(this), "login");
        rootLayout.show(rootPanel, "login");

        pack();
        setLocationRelativeTo(null);
    }

    // ── Called after login ────────────────────────────────────
    public void showMain() {
        buildMainLayout();
        rootLayout.show(rootPanel, "main");
        refreshSidebar();
    }

    private void buildMainLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BG_APP);

        sidebarPanel = buildSidebar();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(Theme.BG_PANEL);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Instantiate all panels
        dashPanel = new DashboardPanel();
        invPanel  = new InventarioPanel(this);
        vitPanel  = new VitrinaPanel(this);
        offPanel  = new OfertasPanel(this);

        contentPanel.add(dashPanel, "dashboard");
        contentPanel.add(invPanel,  "inventario");
        contentPanel.add(vitPanel,  "vitrina");
        contentPanel.add(offPanel,  "ofertas");

        if (DataStore.getInstance().getUsuarioActual().isAdmin()) {
            admPanel = new AdminPanel(this);
            contentPanel.add(admPanel, "admin");
        }

        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        rootPanel.add(mainPanel, "main");
        navigateTo("dashboard");
    }

    // ── Sidebar ───────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_SIDEBAR);
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(Theme.BORDER);
                g2.drawLine(getWidth()-1, 0, getWidth()-1, getHeight());
            }
        };
        sb.setPreferredSize(new Dimension(230, 0));
        sb.setOpaque(false);
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));

        // Logo
        JPanel logo = new JPanel(); logo.setOpaque(false);
        logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
        logo.setBorder(BorderFactory.createEmptyBorder(24,20,18,20));
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        JLabel logoIcon = new JLabel("⬡"); logoIcon.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14)); logoIcon.setForeground(Theme.GOLD);
        JLabel logoName = Theme.label("NuMisMática", Theme.GOLD, 18, Font.BOLD);
        JLabel logoSub  = Theme.label("Coleccionismo Numismático", Theme.TEXT_MUTED, 10, Font.PLAIN);
        logoIcon.setAlignmentX(LEFT_ALIGNMENT); logoName.setAlignmentX(LEFT_ALIGNMENT); logoSub.setAlignmentX(LEFT_ALIGNMENT);
        logo.add(logoName); logo.add(Box.createVerticalStrut(3)); logo.add(logoSub);
        sb.add(logo);

        // User info
        Usuario u = DataStore.getInstance().getUsuarioActual();
        JPanel userInfo = new JPanel(); userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setBorder(BorderFactory.createEmptyBorder(8,20,14,20));
        userInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        JPanel avatar = avatar(u.getNombre());
        avatar.setAlignmentX(LEFT_ALIGNMENT);
        JLabel nameL = Theme.label(u.getNombre(), Theme.TEXT_PRIMARY, 13, Font.BOLD);
        JLabel roleL = Theme.label(u.isAdmin() ? "Administrador" : "Coleccionista", Theme.TEXT_MUTED, 11, Font.PLAIN);
        nameL.setAlignmentX(LEFT_ALIGNMENT); roleL.setAlignmentX(LEFT_ALIGNMENT);
        userInfo.add(nameL); userInfo.add(roleL);
        sb.add(userInfo);

        sb.add(sidebarSep());

        // Nav
        boolean isAdmin = u.isAdmin();
        navSections = isAdmin
                ? new String[]{"dashboard","inventario","vitrina","ofertas","admin"}
                : new String[]{"dashboard","inventario","vitrina","ofertas"};
        String[] labels = isAdmin
                ? new String[]{"Inicio","Mi Colección","Vitrina","Ofertas","Administración"}
                : new String[]{"Inicio","Mi Colección","Vitrina","Ofertas"};
        String[] icons = {"🏠","🗂","🏛","📬","⚙"};

        navButtons = new JButton[navSections.length];
        for (int i=0; i<navSections.length; i++) {
            JPanel navItem = new JPanel(new BorderLayout(0,0));
            navItem.setOpaque(false);
            navItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

            int fi = i;
            JButton btn = navButton(icons[i], labels[i], navSections[i]);
            navButtons[i] = btn;

            navItem.add(btn, BorderLayout.CENTER);

            // Add badge for offers/messages
            if ("ofertas".equals(navSections[i])) {
                ofertasBadge = notifBadge();
                navItem.add(ofertasBadge, BorderLayout.EAST);
            }

            sb.add(navItem);
            if (i==3 && isAdmin) { sb.add(sidebarSep()); }
        }

        sb.add(Box.createVerticalGlue());
        sb.add(sidebarSep());

        // Logout
        JButton logout = new JButton("↩  Cerrar Sesión");
        logout.setOpaque(false); logout.setContentAreaFilled(false);
        logout.setBorderPainted(false); logout.setFocusPainted(false);
        logout.setForeground(Theme.TEXT_MUTED); logout.setFont(Theme.plain(13));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setBorder(BorderFactory.createEmptyBorder(14,20,14,20));
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        logout.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { logout.setForeground(Theme.DANGER); }
            public void mouseExited(MouseEvent e)  { logout.setForeground(Theme.TEXT_MUTED); }
        });
        logout.addActionListener(e -> doLogout());
        sb.add(logout);
        sb.add(Box.createVerticalStrut(6));

        return sb;
    }

    private JButton navButton(String icon, String label, String section) {
        JButton b = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                boolean active = currentSection.equals(section);
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    g2.setColor(new Color(212,175,55,18));
                    g2.fillRect(0,0,getWidth(),getHeight());
                    g2.setColor(Theme.GOLD);
                    g2.fillRect(0,0,3,getHeight());
                }
                setForeground(active ? Theme.GOLD : Theme.TEXT_SECONDARY);
                super.paintComponent(g);
            }
        };
        b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setFont(Theme.plain(13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(0,20,0,14));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { if (!currentSection.equals(section)) b.setForeground(Theme.TEXT_PRIMARY); }
            public void mouseExited(MouseEvent e)  { if (!currentSection.equals(section)) b.setForeground(Theme.TEXT_SECONDARY); }
        });
        b.addActionListener(e -> navigateTo(section));
        return b;
    }

    private JLabel notifBadge() {
        JLabel l = new JLabel("") {
            @Override protected void paintComponent(Graphics g) {
                if (getText().isEmpty()) return;
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.DANGER); g2.fillOval(0,0,getWidth(),getHeight());
                super.paintComponent(g);
            }
        };
        l.setForeground(Color.WHITE); l.setFont(Theme.bold(10));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setPreferredSize(new Dimension(20,20));
        l.setBorder(BorderFactory.createEmptyBorder(0,0,0,12));
        return l;
    }

    private JPanel avatar(String name) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.GOLD_DIM); g2.fillOval(0,0,getWidth(),getHeight());
                g2.setColor(Theme.GOLD); g2.setFont(Theme.bold(11));
                String init = name.isEmpty()?"?":String.valueOf(name.charAt(0)).toUpperCase();
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(init, (getWidth()-fm.stringWidth(init))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        p.setPreferredSize(new Dimension(28,28)); p.setMaximumSize(new Dimension(28,28)); p.setOpaque(false);
        return p;
    }

    private Component sidebarSep() {
        JSeparator s = Theme.separator();
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    // ── Navigation ────────────────────────────────────────────
    public void navigateTo(String section) {
        currentSection = section;
        contentLayout.show(contentPanel, section);
        if (sidebarPanel != null) sidebarPanel.repaint();
        if (navButtons != null) for (JButton b : navButtons) b.repaint();

        // Refresh target panel
        switch(section) {
            case "dashboard"  -> dashPanel.refresh();
            case "inventario" -> invPanel.refresh();
            case "vitrina"    -> vitPanel.refresh();
            case "ofertas"    -> offPanel.refresh();
            case "admin"      -> { if (admPanel!=null) admPanel.refresh(); }
        }
    }

    public void refreshSidebar() {
        long pendientes = DataStore.getInstance().countOfertasPendientes();
        long mensajes   = DataStore.getInstance().countMensajesNoLeidos();
        long total = pendientes + mensajes;
        if (ofertasBadge != null) {
            ofertasBadge.setText(total>0 ? String.valueOf(total) : "");
            ofertasBadge.repaint();
        }
        if (dashPanel != null) dashPanel.refresh();
    }

    private void doLogout() {
        int r = JOptionPane.showConfirmDialog(this,
                "¿Cerrar sesión?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        DataStore.getInstance().setUsuarioActual(null);
        // Remove main panel and recreate login
        rootPanel.removeAll();
        rootPanel.add(new com.numismatica.ui.panels.LoginPanel(this), "login");
        rootLayout.show(rootPanel, "login");
        rootPanel.revalidate(); rootPanel.repaint();
    }
}
