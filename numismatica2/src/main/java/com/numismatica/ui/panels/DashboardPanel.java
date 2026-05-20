package com.numismatica.ui.panels;

import com.numismatica.dao.DataStore;
import com.numismatica.model.*;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final DataStore ds = DataStore.getInstance();
    private JPanel body;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_PANEL);
        refresh();
    }

    public void refresh() {
        removeAll();
        Usuario u = ds.getUsuarioActual();

        // ── Header ────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        JLabel welcome = Theme.label("Bienvenido, " + u.getNombre(), Theme.TEXT_PRIMARY, 22, Font.BOLD);
        JLabel sub     = Theme.label("Aquí tienes el resumen de tu colección", Theme.TEXT_SECONDARY, 13, Font.PLAIN);
        JPanel ht = new JPanel(); ht.setOpaque(false);
        ht.setLayout(new BoxLayout(ht, BoxLayout.Y_AXIS));
        ht.add(welcome); ht.add(Box.createVerticalStrut(4)); ht.add(sub);

        // Date
        JLabel dateLabel = Theme.label(
                java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy")),
                Theme.TEXT_MUTED, 12, Font.PLAIN);
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        header.add(ht, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);

        // ── Stats row ─────────────────────────────────────────
        long monedas = ds.countPiezasTipo(Pieza.Tipo.MONEDA);
        long billetes= ds.countPiezasTipo(Pieza.Tipo.BILLETE);
        long publicas= ds.countPiezasPublicas();
        long ofertas = ds.countOfertasPendientes();
        long mensajes= ds.countMensajesNoLeidos();

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setOpaque(false);
        stats.add(statCard("Monedas",           String.valueOf(monedas),  "en tu colección",     Theme.INFO,    "🪙"));
        stats.add(statCard("Billetes",           String.valueOf(billetes), "en tu colección",     Theme.WARNING, "💵"));
        stats.add(statCard("En Exhibición",      String.valueOf(publicas), "visibles al público", Theme.GOLD,    "🏛"));
        stats.add(statCard("Ofertas Pendientes", String.valueOf(ofertas),  "esperan respuesta",   Theme.SUCCESS, "📬"));
        stats.add(statCard("Mensajes Nuevos",    String.valueOf(mensajes), "sin leer",            Theme.DANGER,  "💬"));

        // ── Recent pieces ─────────────────────────────────────
        JPanel recentSection = new JPanel(new BorderLayout(0,12));
        recentSection.setOpaque(false);

        JLabel recentTitle = Theme.label("Mis últimas piezas agregadas", Theme.TEXT_PRIMARY, 15, Font.BOLD);
        recentSection.add(recentTitle, BorderLayout.NORTH);

        JPanel cards = new JPanel();
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        cards.setOpaque(false);

        List<Pieza> piezas = ds.getMisPiezas();
        if (piezas.isEmpty()) {
            JLabel e = Theme.label("No has añadido piezas aún. Ve a 'Mi Colección' para empezar.", Theme.TEXT_MUTED, 13, Font.ITALIC);
            e.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));
            cards.add(e);
        } else {
            int limit = Math.min(4, piezas.size());
            for (int i = 0; i < limit; i++) {
                Pieza p = piezas.get(i);
                cards.add(smallPiezaRow(p));
                if (i < limit-1) {
                    JSeparator sep = Theme.separator();
                    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    cards.add(sep);
                }
            }
        }

        JPanel cardsWrapper = Theme.card();
        cardsWrapper.setLayout(new BorderLayout());
        cardsWrapper.add(cards, BorderLayout.CENTER);
        recentSection.add(cardsWrapper, BorderLayout.CENTER);

        // ── Received offers summary ───────────────────────────
        JPanel offersSection = new JPanel(new BorderLayout(0,12));
        offersSection.setOpaque(false);
        JLabel offTitle = Theme.label("Últimas ofertas recibidas", Theme.TEXT_PRIMARY, 15, Font.BOLD);
        offersSection.add(offTitle, BorderLayout.NORTH);

        JPanel offerCards = new JPanel();
        offerCards.setLayout(new BoxLayout(offerCards, BoxLayout.Y_AXIS));
        offerCards.setOpaque(false);

        List<Oferta> ofertasList = ds.getOfertasRecibidas();
        if (ofertasList.isEmpty()) {
            offerCards.add(Theme.label("Aún no has recibido ofertas.", Theme.TEXT_MUTED, 13, Font.ITALIC));
        } else {
            int limit2 = Math.min(3, ofertasList.size());
            for (int i = 0; i < limit2; i++) {
                offerCards.add(smallOfertaRow(ofertasList.get(i)));
                if (i < limit2-1) {
                    JSeparator sep = Theme.separator();
                    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    offerCards.add(sep);
                }
            }
        }
        JPanel offWrapper = Theme.card();
        offWrapper.setLayout(new BorderLayout());
        offWrapper.add(offerCards, BorderLayout.CENTER);
        offersSection.add(offWrapper, BorderLayout.CENTER);

        // ── Bottom two cols ───────────────────────────────────
        JPanel bottom = new JPanel(new GridLayout(1,2,16,0));
        bottom.setOpaque(false);
        bottom.add(recentSection);
        bottom.add(offersSection);

        // ── Assemble ──────────────────────────────────────────
        body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Theme.BG_PANEL);
        body.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));
        body.add(header);
        body.add(stats);
        body.add(Box.createVerticalStrut(24));
        body.add(bottom);

        add(Theme.scroll(body), BorderLayout.CENTER);
        revalidate(); repaint();
    }

    private JPanel statCard(String title, String value, String sub, Color color, String icon) {
        JPanel c = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(Theme.BORDER);  g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                // Left accent bar
                g2.setColor(color); g2.fillRoundRect(0,0,4,getHeight(),4,4);
            }
        };
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(18,20,18,20));

        JLabel iconLbl = new JLabel(icon); iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel valLbl  = Theme.label(value, Theme.TEXT_PRIMARY, 30, Font.BOLD);
        valLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel titLbl  = Theme.label(title, color, 12, Font.BOLD);
        titLbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subLbl  = Theme.label(sub, Theme.TEXT_MUTED, 11, Font.PLAIN);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        c.add(iconLbl); c.add(Box.createVerticalStrut(8));
        c.add(valLbl);  c.add(Box.createVerticalStrut(2));
        c.add(titLbl);  c.add(subLbl);
        return c;
    }

    private JPanel smallPiezaRow(Pieza p) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));

        JLabel name = Theme.label(p.getNombre(), Theme.TEXT_PRIMARY, 13, Font.BOLD);
        JLabel info = Theme.label(p.getAnio() + " · " + p.getPais(), Theme.TEXT_MUTED, 11, Font.PLAIN);
        JPanel left = new JPanel(); left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(name); left.add(info);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.setOpaque(false);
        right.add(tipoBadge(p.getTipo()));
        right.add(estadoBadge(p.getEstado()));
        right.add(visBadge(p.getVisibilidad()));

        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JPanel smallOfertaRow(Oferta o) {
        JPanel row = new JPanel(new BorderLayout(12,0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(10,0,10,0));

        JLabel pieza = Theme.label(o.getNombrePieza(), Theme.TEXT_PRIMARY, 13, Font.BOLD);
        JLabel from  = Theme.label("De: " + o.getNombreComprador() + " · " + o.getFechaFormateada(), Theme.TEXT_MUTED, 11, Font.PLAIN);
        JPanel left = new JPanel(); left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(pieza); left.add(from);

        JLabel monto = Theme.label("$" + String.format("%,.0f", o.getMonto()), Theme.GOLD, 14, Font.BOLD);
        Color estadoColor = o.getEstado()==Oferta.Estado.ACEPTADA? Theme.SUCCESS : o.getEstado()==Oferta.Estado.RECHAZADA? Theme.DANGER : Theme.WARNING;
        JLabel estado = Theme.badge(o.getEstado().toString(), estadoColor);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); right.setOpaque(false);
        right.add(estado); right.add(monto);

        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    // helpers
    static JLabel tipoBadge(Pieza.Tipo t) {
        return Theme.badge(t==Pieza.Tipo.MONEDA?"MONEDA":"BILLETE", t==Pieza.Tipo.MONEDA? Theme.INFO : Theme.WARNING);
    }
    static JLabel estadoBadge(Pieza.Estado e) {
        Color c = switch(e) { case EXCELENTE->Theme.SUCCESS; case BUENO->Theme.WARNING; case REGULAR->new Color(255,150,50); default->Theme.DANGER; };
        return Theme.badge(e.toString(), c);
    }
    static JLabel visBadge(Pieza.Visibilidad v) {
        return Theme.badge(v==Pieza.Visibilidad.EXHIBICION?"EXHIBICIÓN":"PRIVADO",
                v==Pieza.Visibilidad.EXHIBICION? Theme.GOLD : Theme.TEXT_MUTED);
    }
}
