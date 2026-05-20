package com.numismatica.ui.panels;

import com.numismatica.dao.DataStore;
import com.numismatica.model.*;
import com.numismatica.ui.AppWindow;
import com.numismatica.util.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {
    private final DataStore ds = DataStore.getInstance();
    private final AppWindow app;
    private DefaultTableModel piezasModel, usuariosModel;
    private JTable piezasTable, usuariosTable;
    private JLabel piezasCount, usersCount;

    public AdminPanel(AppWindow app) {
        this.app = app;
        setLayout(new BorderLayout(0,0));
        setBackground(Theme.BG_PANEL);
        build();
    }

    private void build() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(0,0,20,0));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); titleRow.setOpaque(false);
        titleRow.add(Theme.label("⚙", Theme.GOLD, 20, Font.BOLD));
        titleRow.add(Theme.title("Panel de Administración"));
        topBar.add(titleRow, BorderLayout.WEST);
        topBar.add(Theme.label("Modera el contenido y gestiona los usuarios de la plataforma", Theme.TEXT_SECONDARY, 12, Font.PLAIN), BorderLayout.SOUTH);

        // Stats mini row
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        statsRow.setBackground(Theme.BG_PANEL);
        statsRow.setBorder(BorderFactory.createEmptyBorder(0,0,14,0));
        piezasCount = Theme.label("", Theme.TEXT_MUTED, 12, Font.PLAIN);
        usersCount  = Theme.label("", Theme.TEXT_MUTED, 12, Font.PLAIN);
        statsRow.add(piezasCount); statsRow.add(usersCount);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.add(topBar,    BorderLayout.NORTH);
        header.add(statsRow,  BorderLayout.CENTER);

        // Tabbed panes
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG_CARD);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setFont(Theme.bold(13));
        tabs.addTab("📦  Catálogo de Piezas", buildPiezasTab());
        tabs.addTab("👥  Usuarios Registrados", buildUsuariosTab());
        tabs.addTab("📊  Estadísticas", buildStatsTab());

        add(header, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildPiezasTab() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(12,0,0,0));

        String[] cols = {"ID","Nombre","Tipo","Estado","Visibilidad","Propietario","Año","Valor COP"};
        piezasModel = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
        piezasTable = styledTable(piezasModel);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Theme.BG_PANEL);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));

        JLabel hint = Theme.label("Selecciona una pieza y usa las acciones para moderarla.", Theme.TEXT_MUTED, 11, Font.ITALIC);

        JButton bajaBtn = Theme.btnDanger("🗑 Dar de Baja");
        bajaBtn.addActionListener(e -> {
            int row = piezasTable.getSelectedRow();
            if (row<0) { JOptionPane.showMessageDialog(this,"Selecciona una pieza primero."); return; }
            int id   = (int) piezasModel.getValueAt(row,0);
            String n = (String) piezasModel.getValueAt(row,1);
            String prop = (String) piezasModel.getValueAt(row,5);
            int r = JOptionPane.showConfirmDialog(this,
                    "<html>¿Dar de baja la pieza <b>\""+n+"\"</b> de "+prop+"?<br>El usuario será notificado.</html>",
                    "Moderar Pieza", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r==JOptionPane.YES_OPTION) { ds.eliminarPiezaAdmin(id); refresh(); app.refreshSidebar(); }
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); btns.setOpaque(false);
        btns.add(bajaBtn);
        toolbar.add(hint, BorderLayout.WEST); toolbar.add(btns, BorderLayout.EAST);

        p.add(toolbar, BorderLayout.NORTH);
        p.add(Theme.scroll(piezasTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildUsuariosTab() {
        JPanel p = new JPanel(new BorderLayout(0,10));
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(12,0,0,0));

        String[] cols = {"ID","Nombre","Email","Rol","Estado","Fecha Registro"};
        usuariosModel = new DefaultTableModel(cols,0) { public boolean isCellEditable(int r,int c){return false;} };
        usuariosTable = styledTable(usuariosModel);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(Theme.BG_PANEL);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));

        JButton delBtn = Theme.btnDanger("🚫 Desactivar Usuario");
        delBtn.addActionListener(e -> {
            int row = usuariosTable.getSelectedRow();
            if (row<0) { JOptionPane.showMessageDialog(this,"Selecciona un usuario primero."); return; }
            int id = (int) usuariosModel.getValueAt(row,0);
            if (id == ds.getUsuarioActual().getId()) { JOptionPane.showMessageDialog(this,"No puedes desactivarte a ti mismo."); return; }
            String nombre = (String) usuariosModel.getValueAt(row,1);
            int r = JOptionPane.showConfirmDialog(this,
                    "<html>¿Desactivar al usuario <b>"+nombre+"</b>?<br>No podrá iniciar sesión.</html>",
                    "Gestionar Usuario", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (r==JOptionPane.YES_OPTION) { ds.desactivarUsuario(id); refresh(); }
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); btns.setOpaque(false);
        btns.add(delBtn);
        toolbar.add(Theme.label("Selecciona un usuario para gestionarlo.", Theme.TEXT_MUTED, 11, Font.ITALIC), BorderLayout.WEST);
        toolbar.add(btns, BorderLayout.EAST);

        p.add(toolbar, BorderLayout.NORTH);
        p.add(Theme.scroll(usuariosTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStatsTab() {
        JPanel p = new JPanel(new GridLayout(2,3,16,16));
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(20,0,0,0));

        List<Pieza>   piezas   = ds.getPiezasAdmin();
        List<Usuario> usuarios = ds.getUsuarios();

        long monedas  = piezas.stream().filter(x->x.getTipo()==Pieza.Tipo.MONEDA).count();
        long billetes = piezas.stream().filter(x->x.getTipo()==Pieza.Tipo.BILLETE).count();
        long exhib    = piezas.stream().filter(x->x.getVisibilidad()==Pieza.Visibilidad.EXHIBICION).count();
        long admins   = usuarios.stream().filter(Usuario::isAdmin).count();
        long colec    = usuarios.stream().filter(x->!x.isAdmin()).count();

        p.add(bigStat("Total Piezas",     String.valueOf(piezas.size()),   Theme.GOLD));
        p.add(bigStat("Monedas",          String.valueOf(monedas),         Theme.INFO));
        p.add(bigStat("Billetes",         String.valueOf(billetes),        Theme.WARNING));
        p.add(bigStat("En Exhibición",    String.valueOf(exhib),           Theme.SUCCESS));
        p.add(bigStat("Coleccionistas",   String.valueOf(colec),           Theme.TEXT_PRIMARY));
        p.add(bigStat("Administradores",  String.valueOf(admins),          Theme.DANGER));
        return p;
    }

    private JPanel bigStat(String label, String value, Color color) {
        JPanel c = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD); g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(Theme.BORDER);  g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
            }
        };
        c.setOpaque(false);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        JLabel v = Theme.label(value, color, 38, Font.BOLD); v.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = Theme.label(label, Theme.TEXT_MUTED, 13, Font.PLAIN); l.setAlignmentX(LEFT_ALIGNMENT);
        c.add(v); c.add(Box.createVerticalStrut(4)); c.add(l);
        return c;
    }

    public void refresh() {
        // Piezas
        piezasModel.setRowCount(0);
        List<Pieza> piezas = ds.getPiezasAdmin();
        for (Pieza p : piezas) {
            piezasModel.addRow(new Object[]{
                p.getId(), p.getNombre(), p.getTipo(), p.getEstado(),
                p.getVisibilidad(), ds.getNombreUsuario(p.getPropietarioId()),
                p.getAnio(),
                p.getValorEstimado()>0 ? String.format("%,.0f",p.getValorEstimado()) : "—"
            });
        }
        // Usuarios
        usuariosModel.setRowCount(0);
        for (Usuario u : ds.getUsuarios()) {
            usuariosModel.addRow(new Object[]{
                u.getId(), u.getNombre(), u.getEmail(),
                u.isAdmin()?"ADMIN":"COLECCIONISTA",
                u.isActivo()?"ACTIVO":"INACTIVO",
                u.getFechaRegistro().toLocalDate().toString()
            });
        }
        if (piezasCount != null) piezasCount.setText("Total piezas: " + piezas.size());
        if (usersCount  != null) usersCount.setText("Total usuarios: " + ds.getUsuarios().size());
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(Theme.BG_CARD); t.setForeground(Theme.TEXT_PRIMARY);
        t.setGridColor(Theme.BORDER);   t.setFont(Theme.plain(12));
        t.setRowHeight(32);
        t.setSelectionBackground(new Color(212,175,55,50));
        t.setSelectionForeground(Theme.TEXT_PRIMARY);
        t.setShowVerticalLines(false);
        t.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        t.getTableHeader().setForeground(Theme.GOLD);
        t.getTableHeader().setFont(Theme.bold(12));
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER));
        t.setIntercellSpacing(new Dimension(12,0));
        return t;
    }
}
