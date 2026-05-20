package com.numismatica.ui.panels;

import com.numismatica.dao.DataStore;
import com.numismatica.model.*;
import com.numismatica.ui.dialogs.OfertaDialog;
import com.numismatica.ui.AppWindow;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VitrinaPanel extends JPanel {
    private final DataStore ds = DataStore.getInstance();
    private final AppWindow app;
    private JPanel listPanel;
    private JTextField searchField;
    private JComboBox<String> filterTipo, filterEstado;
    private JLabel countLabel;

    public VitrinaPanel(AppWindow app) {
        this.app = app;
        setLayout(new BorderLayout(0,0));
        setBackground(Theme.BG_PANEL);
        build();
    }

    private void build() {
        JPanel topBar = new JPanel(new BorderLayout(12,4));
        topBar.setBackground(Theme.BG_PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); titleRow.setOpaque(false);
        titleRow.add(Theme.title("Vitrina de la Comunidad"));
        countLabel = Theme.label("", Theme.TEXT_MUTED, 12, Font.PLAIN);
        titleRow.add(countLabel);
        topBar.add(titleRow, BorderLayout.NORTH);
        topBar.add(Theme.label("Explora las colecciones públicas y envía ofertas a los dueños", Theme.TEXT_SECONDARY, 12, Font.PLAIN), BorderLayout.CENTER);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setBackground(Theme.BG_PANEL);
        filters.setBorder(BorderFactory.createEmptyBorder(0,0,14,0));

        searchField  = Theme.input("Buscar por nombre, año, país, descripción...");
        searchField.setPreferredSize(new Dimension(280, 36));
        filterTipo   = Theme.combo(new String[]{"Todos los tipos","MONEDA","BILLETE"});
        filterEstado = Theme.combo(new String[]{"Todos los estados","EXCELENTE","BUENO","REGULAR","MALO"});
        for (JComboBox<?> cb : new JComboBox[]{filterTipo,filterEstado})
            cb.setPreferredSize(new Dimension(160, 36));

        JButton searchBtn = Theme.btnPrimary("Buscar");
        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());

        filters.add(searchField); filters.add(filterTipo); filters.add(filterEstado); filters.add(searchBtn);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.add(topBar,   BorderLayout.NORTH);
        header.add(filters,  BorderLayout.SOUTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BG_PANEL);

        add(header, BorderLayout.NORTH);
        add(Theme.scroll(listPanel), BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        listPanel.removeAll();
        String q = searchField != null ? searchField.getText().trim() : "";
        int ti = filterTipo   != null ? filterTipo.getSelectedIndex()   : 0;
        int ei = filterEstado != null ? filterEstado.getSelectedIndex() : 0;

        Pieza.Tipo    tipo   = ti==0 ? null : Pieza.Tipo.values()[ti-1];
        Pieza.Estado  estado = ei==0 ? null : Pieza.Estado.values()[ei-1];

        List<Pieza> piezas = ds.buscarPiezas(q, tipo, estado);
        if (countLabel != null) countLabel.setText(piezas.size() + " resultado" + (piezas.size()!=1?"s":""));

        if (piezas.isEmpty()) {
            JPanel empty = new JPanel(); empty.setOpaque(false);
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setBorder(BorderFactory.createEmptyBorder(60,0,0,0));
            JLabel icon = new JLabel("🔍"); icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42)); icon.setAlignmentX(CENTER_ALIGNMENT);
            JLabel msg = Theme.label("No se encontraron piezas", Theme.TEXT_SECONDARY, 15, Font.BOLD); msg.setAlignmentX(CENTER_ALIGNMENT);
            JLabel sub = Theme.label("Prueba con otros criterios de búsqueda", Theme.TEXT_MUTED, 12, Font.PLAIN); sub.setAlignmentX(CENTER_ALIGNMENT);
            empty.add(icon); empty.add(Box.createVerticalStrut(10)); empty.add(msg); empty.add(Box.createVerticalStrut(4)); empty.add(sub);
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
            private boolean hover=false;
            { addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hover=true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e)  { hover=false; repaint(); }
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover? Theme.BG_CARD_HOVER : Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(Theme.BORDER); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                Color bar = p.getTipo()==Pieza.Tipo.MONEDA? Theme.INFO : Theme.WARNING;
                g2.setColor(bar); g2.fillRoundRect(0,0,4,getHeight(),4,4);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14,20,14,16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel icon = new JLabel(p.getTipo()==Pieza.Tipo.MONEDA?"🪙":"💵");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        icon.setPreferredSize(new Dimension(40,40));

        JPanel info = new JPanel(); info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel nameL = Theme.label(p.getNombre(), Theme.TEXT_PRIMARY, 14, Font.BOLD);
        String owner = ds.getNombreUsuario(p.getPropietarioId());
        String meta  = p.getAnio() + " · " + (p.getPais()!=null&&!p.getPais().isEmpty()?p.getPais():"") + " · Coleccionista: " + owner;
        JLabel metaL = Theme.label(meta, Theme.TEXT_MUTED, 11, Font.PLAIN);
        String descT = p.getDescripcion().length()>100 ? p.getDescripcion().substring(0,100)+"…" : p.getDescripcion();
        JLabel descL = Theme.label(descT, Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        info.add(nameL); info.add(Box.createVerticalStrut(2));
        info.add(metaL); info.add(Box.createVerticalStrut(4));
        info.add(descL);

        JPanel right = new JPanel(); right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setPreferredSize(new Dimension(200,0));

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT,4,0)); badges.setOpaque(false);
        badges.add(DashboardPanel.tipoBadge(p.getTipo()));
        badges.add(DashboardPanel.estadoBadge(p.getEstado()));

        String valStr = p.getValorEstimado()>0 ? "~$"+String.format("%,.0f",p.getValorEstimado()) : "Precio no indicado";
        JLabel valL = Theme.label(valStr, Theme.GOLD, 13, Font.BOLD);
        valL.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton ofertaBtn = Theme.btnPrimary("💰 Enviar Oferta");
        ofertaBtn.setFont(Theme.plain(12));
        ofertaBtn.addActionListener(e -> openOfertaDialog(p));

        right.add(badges);
        right.add(Box.createVerticalStrut(6));
        right.add(valL);
        right.add(Box.createVerticalStrut(6));
        right.add(ofertaBtn);

        card.add(icon, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);
        return card;
    }

    private void openOfertaDialog(Pieza p) {
        OfertaDialog d = new OfertaDialog(SwingUtilities.getWindowAncestor(this), p);
        d.setVisible(true);
        if (d.isSent()) app.refreshSidebar();
    }
}
