package com.numismatica.ui.dialogs;

import com.numismatica.dao.DataStore;
import com.numismatica.model.Pieza;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;

public class PiezaDialog extends JDialog {
    private boolean saved = false;
    private final Pieza pieza; // null = new

    private JTextField     nombre, anio, pais, serie, valor;
    private JComboBox<Pieza.Tipo>        tipo;
    private JComboBox<Pieza.Estado>      estado;
    private JComboBox<Pieza.Visibilidad> vis;
    private JTextArea      desc;

    public PiezaDialog(Window parent, Pieza existente) {
        super(parent, existente==null ? "Añadir Nueva Pieza" : "Editar Pieza", ModalityType.APPLICATION_MODAL);
        this.pieza = existente;
        setBackground(Theme.BG_CARD);
        getContentPane().setBackground(Theme.BG_CARD);
        build();
        pack();
        setMinimumSize(new Dimension(500, 600));
        setLocationRelativeTo(parent);
    }

    private void build() {
        JPanel main = new JPanel();
        main.setBackground(Theme.BG_CARD);
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(28,32,28,32));

        // Title
        JLabel title = Theme.label(pieza==null?"Nueva Pieza":"Editar Pieza", Theme.GOLD, 18, Font.BOLD);
        JLabel sub   = Theme.label(pieza==null?"Completa los campos para añadir tu pieza":"Modifica los campos necesarios", Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        title.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        // Fields
        nombre = Theme.input("Ej: Peso Colombiano 1959");
        anio   = Theme.input("Ej: 1959");
        pais   = Theme.input("Ej: Colombia");
        serie  = Theme.input("Ej: Serie A (opcional)");
        valor  = Theme.input("Ej: 85000");
        tipo   = Theme.combo(Pieza.Tipo.values());
        estado = Theme.combo(Pieza.Estado.values());
        vis    = Theme.combo(Pieza.Visibilidad.values());
        desc   = Theme.textArea();
        desc.setRows(3);

        for (JComponent c : new JComponent[]{nombre,anio,pais,serie,valor,tipo,estado,vis})
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        if (pieza != null) {
            nombre.setText(pieza.getNombre());
            anio.setText(String.valueOf(pieza.getAnio()));
            pais.setText(pieza.getPais() != null ? pieza.getPais() : "");
            serie.setText(pieza.getSerie() != null ? pieza.getSerie() : "");
            valor.setText(pieza.getValorEstimado() > 0 ? String.valueOf((long)pieza.getValorEstimado()) : "");
            tipo.setSelectedItem(pieza.getTipo());
            estado.setSelectedItem(pieza.getEstado());
            vis.setSelectedItem(pieza.getVisibilidad());
            desc.setText(pieza.getDescripcion());
        }

        // 2-col grid for small fields
        JPanel grid = new JPanel(new GridLayout(1,2,12,0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        grid.add(fieldBlock("Tipo *",   tipo));
        grid.add(fieldBlock("Estado *", estado));

        JPanel grid2 = new JPanel(new GridLayout(1,2,12,0));
        grid2.setOpaque(false);
        grid2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        grid2.add(fieldBlock("Año *", anio));
        grid2.add(fieldBlock("Valor estimado (COP)", valor));

        JPanel grid3 = new JPanel(new GridLayout(1,2,12,0));
        grid3.setOpaque(false);
        grid3.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        grid3.add(fieldBlock("País", pais));
        grid3.add(fieldBlock("Serie / Referencia", serie));

        // Visibilidad radio-style
        JPanel visBlock = fieldBlock("Visibilidad", vis);

        // Buttons
        JButton cancel = Theme.btnSecondary("Cancelar");
        JButton save   = Theme.btnPrimary(pieza==null ? "Guardar Pieza" : "Actualizar");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> doSave());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(cancel); btnRow.add(save);
        btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));

        // Error
        JLabel err = Theme.label("", Theme.DANGER, 12, Font.PLAIN);
        err.setAlignmentX(LEFT_ALIGNMENT);

        save.addActionListener(e2 -> err.setText(""));

        main.add(title); main.add(Box.createVerticalStrut(4));
        main.add(sub);   main.add(Box.createVerticalStrut(22));
        main.add(wrapFull("Nombre de la pieza *", nombre)); main.add(Box.createVerticalStrut(10));
        main.add(grid);  main.add(Box.createVerticalStrut(10));
        main.add(grid2); main.add(Box.createVerticalStrut(10));
        main.add(grid3); main.add(Box.createVerticalStrut(10));
        main.add(wrapFull("Visibilidad", vis)); main.add(Box.createVerticalStrut(10));
        main.add(wrapFull("Descripción", Theme.scroll(desc))); main.add(Box.createVerticalStrut(16));
        main.add(err); main.add(Box.createVerticalStrut(8));
        main.add(btnRow);

        // Store err ref for save action
        save.putClientProperty("err", err);

        add(main);
    }

    private JPanel wrapFull(String lbl, JComponent c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel l = Theme.label(lbl, Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        l.setAlignmentX(LEFT_ALIGNMENT);
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (!(c instanceof JScrollPane))
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(c);
        return p;
    }

    private JPanel fieldBlock(String lbl, JComponent c) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = Theme.label(lbl, Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        l.setAlignmentX(LEFT_ALIGNMENT);
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(l); p.add(Box.createVerticalStrut(4)); p.add(c);
        return p;
    }

    private void doSave() {
        String n   = nombre.getText().trim();
        String a   = anio.getText().trim();
        String pa  = pais.getText().trim();
        String se  = serie.getText().trim();
        String va  = valor.getText().trim();
        String de  = desc.getText().trim();
        Pieza.Tipo     t  = (Pieza.Tipo)     tipo.getSelectedItem();
        Pieza.Estado   es = (Pieza.Estado)   estado.getSelectedItem();
        Pieza.Visibilidad v = (Pieza.Visibilidad) vis.getSelectedItem();

        if (n.isEmpty()) { showErr("El nombre es obligatorio."); return; }
        if (a.isEmpty()) { showErr("El año es obligatorio."); return; }
        int year;
        try { year = Integer.parseInt(a); if(year<1 || year>2025){ showErr("Año no válido."); return; } }
        catch(NumberFormatException e) { showErr("El año debe ser un número."); return; }
        double valNum = 0;
        if (!va.isEmpty()) {
            try { valNum = Double.parseDouble(va.replace(",","").replace("$","").trim()); }
            catch (NumberFormatException e) { showErr("El valor estimado debe ser un número."); return; }
        }

        DataStore ds = DataStore.getInstance();
        if (pieza == null) {
            ds.crearPieza(n, year, pa, se, es, t, v, de, valNum);
        } else {
            ds.actualizarPieza(pieza, n, year, pa, se, es, t, v, de, valNum);
        }
        saved = true;
        dispose();
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error de validación", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isSaved() { return saved; }
}
