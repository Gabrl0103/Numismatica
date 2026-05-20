package com.numismatica.ui.dialogs;

import com.numismatica.dao.DataStore;
import com.numismatica.model.Pieza;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;

public class OfertaDialog extends JDialog {
    private boolean sent = false;
    private final Pieza pieza;
    private JTextField montoField;
    private JTextArea  mensajeArea;

    public OfertaDialog(Window parent, Pieza pieza) {
        super(parent, "Enviar Oferta", ModalityType.APPLICATION_MODAL);
        this.pieza = pieza;
        setBackground(Theme.BG_CARD);
        getContentPane().setBackground(Theme.BG_CARD);
        build();
        pack();
        setMinimumSize(new Dimension(440, 420));
        setLocationRelativeTo(parent);
    }

    private void build() {
        JPanel main = new JPanel();
        main.setBackground(Theme.BG_CARD);
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(28,32,28,32));

        // Header
        JLabel title = Theme.label("Enviar Propuesta de Compra", Theme.GOLD, 17, Font.BOLD);
        title.setAlignmentX(LEFT_ALIGNMENT);

        // Pieza summary card
        JPanel piezaInfo = new JPanel(new BorderLayout(12,0));
        piezaInfo.setBackground(Theme.BG_PANEL);
        piezaInfo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(12,16,12,16)));
        piezaInfo.setAlignmentX(LEFT_ALIGNMENT);
        piezaInfo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JLabel iconL = new JLabel(pieza.getTipo()==Pieza.Tipo.MONEDA?"🪙":"💵");
        iconL.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JPanel piezaTxt = new JPanel(); piezaTxt.setOpaque(false);
        piezaTxt.setLayout(new BoxLayout(piezaTxt, BoxLayout.Y_AXIS));
        piezaTxt.add(Theme.label(pieza.getNombre(), Theme.TEXT_PRIMARY, 14, Font.BOLD));
        piezaTxt.add(Theme.label(pieza.getAnio() + " · " + pieza.getEstado() + " · " + DataStore.getInstance().getNombreUsuario(pieza.getPropietarioId()), Theme.TEXT_MUTED, 11, Font.PLAIN));

        String refVal = pieza.getValorEstimado()>0 ? "Valor estimado: $" + String.format("%,.0f", pieza.getValorEstimado()) : "Sin precio de referencia";
        JLabel valRef = Theme.label(refVal, Theme.GOLD, 12, Font.BOLD);
        valRef.setHorizontalAlignment(SwingConstants.RIGHT);

        piezaInfo.add(iconL, BorderLayout.WEST);
        piezaInfo.add(piezaTxt, BorderLayout.CENTER);
        piezaInfo.add(valRef, BorderLayout.EAST);

        // Form
        montoField   = Theme.input("Ingresa tu oferta en pesos COP");
        montoField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        montoField.setAlignmentX(LEFT_ALIGNMENT);

        mensajeArea  = Theme.textArea();
        mensajeArea.setRows(4);

        JLabel lMonto   = Theme.label("Tu oferta (COP) *", Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        JLabel lMensaje = Theme.label("Mensaje para el vendedor (opcional)", Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        JLabel lPrivacy = Theme.label("🔒 Tu nombre no se mostrará públicamente. La oferta es privada.", Theme.TEXT_MUTED, 11, Font.ITALIC);
        lMonto.setAlignmentX(LEFT_ALIGNMENT);
        lMensaje.setAlignmentX(LEFT_ALIGNMENT);
        lPrivacy.setAlignmentX(LEFT_ALIGNMENT);

        JButton cancel = Theme.btnSecondary("Cancelar");
        JButton send   = Theme.btnPrimary("Enviar Oferta →");
        cancel.addActionListener(e -> dispose());
        send.addActionListener(e -> doSend());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0));
        btnRow.setOpaque(false); btnRow.setAlignmentX(LEFT_ALIGNMENT);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,50));
        btnRow.add(cancel); btnRow.add(send);

        JScrollPane descScroll = Theme.scroll(mensajeArea);
        descScroll.setAlignmentX(LEFT_ALIGNMENT);
        descScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        main.add(title);            main.add(Box.createVerticalStrut(16));
        main.add(piezaInfo);        main.add(Box.createVerticalStrut(20));
        main.add(lMonto);           main.add(Box.createVerticalStrut(4));
        main.add(montoField);       main.add(Box.createVerticalStrut(14));
        main.add(lMensaje);         main.add(Box.createVerticalStrut(4));
        main.add(descScroll);       main.add(Box.createVerticalStrut(10));
        main.add(lPrivacy);         main.add(Box.createVerticalStrut(18));
        main.add(btnRow);

        add(main);
    }

    private void doSend() {
        String montoStr = montoField.getText().trim().replace(",","").replace("$","");
        if (montoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa el monto de tu oferta.", "Campo requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double monto;
        try { monto = Double.parseDouble(montoStr); }
        catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El monto debe ser un número.", "Valor inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (monto <= 0) {
            JOptionPane.showMessageDialog(this, "El monto debe ser mayor a cero.", "Valor inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String mensaje = mensajeArea.getText().trim();
        DataStore.getInstance().crearOferta(pieza.getId(), monto, mensaje);
        sent = true;

        // Show success
        JPanel success = new JPanel(new BorderLayout(0,8));
        success.setOpaque(false);
        success.add(Theme.label("✅ Oferta enviada exitosamente", Theme.SUCCESS, 14, Font.BOLD), BorderLayout.NORTH);
        success.add(Theme.label("El propietario recibirá tu propuesta de $" + String.format("%,.0f", monto) + " COP\ny podrá aceptarla o rechazarla desde su panel.", Theme.TEXT_SECONDARY, 12, Font.PLAIN), BorderLayout.CENTER);
        JOptionPane.showMessageDialog(this, success, "Oferta enviada", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    public boolean isSent() { return sent; }
}
