package com.numismatica.ui.panels;

import com.numismatica.dao.DataStore;
import com.numismatica.model.Pieza;
import com.numismatica.ui.AppWindow;
import com.numismatica.ui.dialogs.PiezaDialog;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class InventarioPanel extends JPanel {
    private final DataStore ds = DataStore.getInstance();
    private final AppWindow app;
    private JPanel listPanel;
    private JTextField searchField;
    private JComboBox<String> filterTipo, filterEstado, filterVis;
    private JLabel countLabel;

    public InventarioPanel(AppWindow app) {
        this.app = app;
        setLayout(new BorderLayout(0,0));
        setBackground(Theme.BG_PANEL);
        build();
    }

    private void build() {
        // ── Top bar ───────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(12,8));
        topBar.setBackground(Theme.BG_PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));

        JLabel title = Theme.title("Mi Colección");
        countLabel   = Theme.label("", Theme.TEXT_MUTED, 12, Font.PLAIN);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.add(title); titleRow.add(countLabel);

        JButton addBtn = Theme.btnPrimary("+ Añadir Pieza");
        addBtn.addActionListener(e -> openAddDialog());

        topBar.add(titleRow, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);

        // ── Filter bar ────────────────────────────────────────
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setBackground(Theme.BG_PANEL);
        filters.setBorder(BorderFactory.createEmptyBorder(0,0,14,0));

        searchField  = Theme.input("Buscar en mi colección...");
        searchField.setPreferredSize(new Dimension(220, 36));

        filterTipo   = Theme.combo(new String[]{"Todos los tipos","MONEDA","BILLETE"});
        filterEstado = Theme.combo(new String[]{"Todos los estados","EXCELENTE","BUENO","REGULAR","MALO"});
        filterVis    = Theme.combo(new String[]{"Toda visibilidad","EXHIBICIÓN","PRIVADO"});
        for (JComboBox<?> cb : new JComboBox[]{filterTipo,filterEstado,filterVis})
            cb.setPreferredSize(new Dimension(160, 36));

        JButton searchBtn = Theme.btnSecondary("Filtrar");
        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());

        filters.add(searchField); filters.add(filterTipo);
        filters.add(filterEstado); filters.add(filterVis);
        filters.add(searchBtn);

        // ── List ─────────────────────────────────────────────
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BG_PANEL);
        listPanel.setBorder(BorderFactory.createEmptyBorder(0,0,16,0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.add(topBar, BorderLayout.NORTH);
        header.add(filters, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(Theme.scroll(listPanel), BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        listPanel.removeAll();
        String q = searchField != null ? searchField.getText().trim() : "";
        int ti = filterTipo   != null ? filterTipo.getSelectedIndex()   : 0;
        int ei = filterEstado != null ? filterEstado.getSelectedIndex() : 0;
        int vi = filterVis    != null ? filterVis.getSelectedIndex()    : 0;

        List<Pieza> piezas = ds.getMisPiezas();

        // Apply local filters
        piezas = piezas.stream()
                .filter(p -> q.isEmpty()
                        || p.getNombre().toLowerCase().contains(q.toLowerCase())
                        || String.valueOf(p.getAnio()).contains(q)
                        || (p.getPais()!=null && p.getPais().toLowerCase().contains(q.toLowerCase())))
                .filter(p -> ti==0 || p.getTipo() == Pieza.Tipo.values()[ti-1])
                .filter(p -> ei==0 || p.getEstado() == Pieza.Estado.values()[ei-1])
                .filter(p -> {
                    if (vi==0) return true;
                    return vi==1 ? p.getVisibilidad()==Pieza.Visibilidad.EXHIBICION
                                 : p.getVisibilidad()==Pieza.Visibilidad.PRIVADO;
                })
                .collect(java.util.stream.Collectors.toList());

        if (countLabel != null)
            countLabel.setText(piezas.size() + " pieza" + (piezas.size()!=1?"s":""));

        if (piezas.isEmpty()) {
            JPanel empty = emptyState();
            empty.setAlignmentX(LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            for (Pieza p : piezas) {
                listPanel.add(piezaCard(p));
                listPanel.add(Box.createVerticalStrut(8));
            }
        }
        listPanel.revalidate(); listPanel.repaint();
    }

    private JPanel piezaCard(Pieza p) {
        JPanel card = new JPanel(new BorderLayout(12,0)) {
            private boolean hover = false;
            { addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hover=true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e)  { hover=false; repaint(); }
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(Theme.BORDER);
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                // Left type bar
                Color barColor = p.getTipo()==Pieza.Tipo.MONEDA ? Theme.INFO : Theme.WARNING;
                g2.setColor(barColor); g2.fillRoundRect(0,0,4,getHeight(),4,4);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14,20,14,16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setAlignmentX(LEFT_ALIGNMENT);

        // Icon
        JLabel icon = new JLabel(p.getTipo()==Pieza.Tipo.MONEDA ? "🪙" : "💵");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        icon.setPreferredSize(new Dimension(40,40));

        // Main info
        JPanel info = new JPanel(); info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel nameL = Theme.label(p.getNombre(), Theme.TEXT_PRIMARY, 14, Font.BOLD);
        String meta = p.getAnio() + (p.getPais()!=null&&!p.getPais().isEmpty() ? " · "+p.getPais() : "")
                    + (p.getSerie()!=null&&!p.getSerie().isEmpty() ? " · "+p.getSerie() : "");
        JLabel metaL = Theme.label(meta, Theme.TEXT_MUTED, 11, Font.PLAIN);
        String descTrunc = p.getDescripcion().length()>90 ? p.getDescripcion().substring(0,90)+"…" : p.getDescripcion();
        JLabel descL = Theme.label(descTrunc, Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        info.add(nameL); info.add(Box.createVerticalStrut(2));
        info.add(metaL); info.add(Box.createVerticalStrut(4));
        info.add(descL);

        // Right: badges + value + actions
        JPanel right = new JPanel(); right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(200,0));

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        badges.setOpaque(false);
        badges.add(DashboardPanel.estadoBadge(p.getEstado()));
        badges.add(DashboardPanel.visBadge(p.getVisibilidad()));

        String valStr = p.getValorEstimado()>0 ? "$"+String.format("%,.0f",p.getValorEstimado()) : "—";
        JLabel valL = Theme.label(valStr, Theme.GOLD, 14, Font.BOLD);
        valL.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        JButton editBtn = Theme.btnGhost("✏ Editar");
        JButton delBtn  = Theme.btnGhost("🗑 Eliminar");
        delBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { delBtn.setForeground(Theme.DANGER); }
            public void mouseExited(java.awt.event.MouseEvent e)  { delBtn.setForeground(Theme.TEXT_SECONDARY); }
        });
        editBtn.addActionListener(e -> openEditDialog(p));
        delBtn.addActionListener(e  -> confirmDelete(p));
        actions.add(editBtn); actions.add(delBtn);

        right.add(badges);
        right.add(Box.createVerticalStrut(4));
        right.add(valL);
        right.add(actions);

        card.add(icon, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private JPanel emptyState() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(60,0,60,0));
        JLabel icon = new JLabel("🗂"); icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        JLabel msg  = Theme.label("Tu colección está vacía", Theme.TEXT_SECONDARY, 16, Font.BOLD);
        msg.setAlignmentX(CENTER_ALIGNMENT);
        JLabel sub  = Theme.label("Añade tu primera moneda o billete para comenzar", Theme.TEXT_MUTED, 13, Font.PLAIN);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        JButton btn = Theme.btnPrimary("+ Añadir primera pieza");
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.addActionListener(e -> openAddDialog());
        p.add(icon); p.add(Box.createVerticalStrut(12));
        p.add(msg);  p.add(Box.createVerticalStrut(6));
        p.add(sub);  p.add(Box.createVerticalStrut(20));
        p.add(btn);
        return p;
    }

    private void openAddDialog() {
        PiezaDialog d = new PiezaDialog(SwingUtilities.getWindowAncestor(this), null);
        d.setVisible(true);
        if (d.isSaved()) { refresh(); app.refreshSidebar(); }
    }

    private void openEditDialog(Pieza p) {
        PiezaDialog d = new PiezaDialog(SwingUtilities.getWindowAncestor(this), p);
        d.setVisible(true);
        if (d.isSaved()) { refresh(); app.refreshSidebar(); }
    }

    private void confirmDelete(Pieza p) {
        JPanel msg = new JPanel(new BorderLayout(0,8));
        msg.setOpaque(false);
        msg.add(Theme.label("¿Eliminar permanentemente?", Theme.TEXT_PRIMARY, 14, Font.BOLD), BorderLayout.NORTH);
        msg.add(Theme.label("\"" + p.getNombre() + "\" será removida de tu inventario.", Theme.TEXT_SECONDARY, 12, Font.PLAIN), BorderLayout.CENTER);
        int r = JOptionPane.showConfirmDialog(this, msg, "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r==JOptionPane.YES_OPTION) {
            ds.eliminarPieza(p.getId());
            refresh(); app.refreshSidebar();
        }
    }
}
