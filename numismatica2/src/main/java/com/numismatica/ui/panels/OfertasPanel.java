package com.numismatica.ui.panels;

import com.numismatica.dao.DataStore;
import com.numismatica.model.Oferta;
import com.numismatica.ui.dialogs.ChatDialog;
import com.numismatica.ui.AppWindow;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class OfertasPanel extends JPanel {
    private final DataStore ds = DataStore.getInstance();
    private final AppWindow app;
    private JPanel recibidasPanel, enviadasPanel;

    public OfertasPanel(AppWindow app) {
        this.app = app;
        setLayout(new BorderLayout(0,0));
        setBackground(Theme.BG_PANEL);
        build();
    }

    private void build() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));
        topBar.add(Theme.title("Gestión de Ofertas"), BorderLayout.WEST);
        topBar.add(Theme.label("Administra las ofertas recibidas y enviadas", Theme.TEXT_SECONDARY, 12, Font.PLAIN), BorderLayout.SOUTH);

        // Two columns
        recibidasPanel = new JPanel(); recibidasPanel.setLayout(new BoxLayout(recibidasPanel, BoxLayout.Y_AXIS)); recibidasPanel.setOpaque(false);
        enviadasPanel  = new JPanel(); enviadasPanel.setLayout(new BoxLayout(enviadasPanel,  BoxLayout.Y_AXIS)); enviadasPanel.setOpaque(false);

        JPanel cols = new JPanel(new GridLayout(1,2,16,0));
        cols.setOpaque(false);

        JPanel leftCol  = col("📬 Ofertas Recibidas", recibidasPanel);
        JPanel rightCol = col("📤 Ofertas Enviadas",  enviadasPanel);
        cols.add(leftCol); cols.add(rightCol);

        add(topBar, BorderLayout.NORTH);
        add(Theme.scroll(cols), BorderLayout.CENTER);
        refresh();
    }

    private JPanel col(String title, JPanel content) {
        JPanel p = new JPanel(new BorderLayout(0,12));
        p.setOpaque(false);
        JLabel t = Theme.label(title, Theme.TEXT_PRIMARY, 15, Font.BOLD);
        t.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));
        p.add(t, BorderLayout.NORTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        recibidasPanel.removeAll();
        enviadasPanel.removeAll();

        List<Oferta> recibidas = ds.getOfertasRecibidas();
        List<Oferta> enviadas  = ds.getOfertasEnviadas();

        if (recibidas.isEmpty()) {
            recibidasPanel.add(emptyMsg("No has recibido ofertas aún.\nPone tus piezas en Exhibición para que otros puedan ofertarte."));
        } else {
            for (Oferta o : recibidas) {
                recibidasPanel.add(ofertaCard(o, true));
                recibidasPanel.add(Box.createVerticalStrut(8));
            }
        }

        if (enviadas.isEmpty()) {
            enviadasPanel.add(emptyMsg("No has enviado ofertas aún.\nExplora la Vitrina para encontrar piezas."));
        } else {
            for (Oferta o : enviadas) {
                enviadasPanel.add(ofertaCard(o, false));
                enviadasPanel.add(Box.createVerticalStrut(8));
            }
        }

        recibidasPanel.revalidate(); recibidasPanel.repaint();
        enviadasPanel.revalidate();  enviadasPanel.repaint();
        app.refreshSidebar();
    }

    private JPanel ofertaCard(Oferta o, boolean recibida) {
        JPanel card = new JPanel(new BorderLayout(0,8));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14,16,14,16)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(LEFT_ALIGNMENT);

        // Header row
        JPanel headerRow = new JPanel(new BorderLayout(8,0));
        headerRow.setOpaque(false);

        JLabel piezaL = Theme.label(o.getNombrePieza(), Theme.TEXT_PRIMARY, 14, Font.BOLD);
        String person = recibida ? ("De: " + o.getNombreComprador()) : ("A: " + o.getNombreVendedor());
        JLabel personL = Theme.label(person + " · " + o.getFechaFormateada(), Theme.TEXT_MUTED, 11, Font.PLAIN);
        JPanel left = new JPanel(); left.setOpaque(false); left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(piezaL); left.add(Box.createVerticalStrut(2)); left.add(personL);

        Color ec = switch(o.getEstado()) { case ACEPTADA->Theme.SUCCESS; case RECHAZADA->Theme.DANGER; default->Theme.WARNING; };
        JLabel estadoB = Theme.badge(o.getEstado().toString(), ec);
        JLabel montoL  = Theme.label("$" + String.format("%,.0f", o.getMonto()) + " COP", Theme.GOLD, 14, Font.BOLD);
        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); rightTop.setOpaque(false);
        rightTop.add(estadoB); rightTop.add(montoL);

        headerRow.add(left, BorderLayout.CENTER);
        headerRow.add(rightTop, BorderLayout.EAST);

        // Mensaje
        if (o.getMensaje()!=null && !o.getMensaje().isEmpty()) {
            JLabel msgL = Theme.label("\"" + o.getMensaje() + "\"", Theme.TEXT_SECONDARY, 12, Font.ITALIC);
            card.add(msgL, BorderLayout.CENTER);
        }

        // Action row
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);

        JButton chatBtn = Theme.btnGhost("💬 Abrir Chat");
        chatBtn.addActionListener(e -> openChat(o));
        actions.add(chatBtn);

        if (recibida && o.getEstado()==Oferta.Estado.PENDIENTE) {
            JButton aceptar   = Theme.btnSuccess("✓ Aceptar");
            JButton rechazar  = Theme.btnDanger("✕ Rechazar");
            aceptar.setFont(Theme.plain(12));
            rechazar.setFont(Theme.plain(12));
            aceptar.addActionListener(e  -> { ds.responderOferta(o.getId(), true);  refresh(); });
            rechazar.addActionListener(e -> { ds.responderOferta(o.getId(), false); refresh(); });
            actions.add(rechazar); actions.add(aceptar);
        }

        card.add(headerRow, BorderLayout.NORTH);
        card.add(actions,   BorderLayout.SOUTH);
        return card;
    }

    private void openChat(Oferta o) {
        ChatDialog d = new ChatDialog(SwingUtilities.getWindowAncestor(this), o);
        d.setVisible(true);
        app.refreshSidebar();
    }

    private JLabel emptyMsg(String txt) {
        JLabel l = new JLabel("<html><center>" + txt.replace("\n","<br>") + "</center></html>");
        l.setForeground(Theme.TEXT_MUTED); l.setFont(Theme.italic(12));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setBorder(BorderFactory.createEmptyBorder(30,10,10,10));
        l.setAlignmentX(CENTER_ALIGNMENT);
        return l;
    }
}
