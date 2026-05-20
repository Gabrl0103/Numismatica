package com.numismatica.ui.dialogs;

import com.numismatica.dao.DataStore;
import com.numismatica.model.*;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ChatDialog extends JDialog {
    private final DataStore ds = DataStore.getInstance();
    private final Oferta oferta;
    private final int myId;
    private final int otherId;

    private JPanel   messagesPanel;
    private JTextArea inputArea;
    private JScrollPane scrollPane;

    public ChatDialog(Window parent, Oferta oferta) {
        super(parent, "Chat Seguro", ModalityType.APPLICATION_MODAL);
        this.oferta  = oferta;
        this.myId    = ds.getUsuarioActual().getId();
        this.otherId = oferta.getCompradorId()==myId ? oferta.getVendedorId() : oferta.getCompradorId();
        setBackground(Theme.BG_CARD);
        getContentPane().setBackground(Theme.BG_CARD);
        build();
        pack();
        setMinimumSize(new Dimension(520, 560));
        setLocationRelativeTo(parent);
        ds.marcarMensajesLeidos(oferta.getId());
        loadMessages();
    }

    private void build() {
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(12,0));
        header.setBackground(Theme.BG_SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(14,18,14,18));

        JLabel titleL = Theme.label("🔒 Chat Seguro · " + oferta.getNombrePieza(), Theme.GOLD, 14, Font.BOLD);
        String otherName = ds.getNombreUsuario(otherId);
        JLabel subL = Theme.label("Conversación con " + otherName + " · Los datos personales están protegidos", Theme.TEXT_MUTED, 11, Font.PLAIN);
        JPanel ht = new JPanel(); ht.setOpaque(false); ht.setLayout(new BoxLayout(ht, BoxLayout.Y_AXIS));
        ht.add(titleL); ht.add(Box.createVerticalStrut(2)); ht.add(subL);

        // Oferta status badge
        Color ec = oferta.getEstado()==Oferta.Estado.PENDIENTE? Theme.WARNING : oferta.getEstado()==Oferta.Estado.ACEPTADA? Theme.SUCCESS : Theme.DANGER;
        JLabel estadoL = Theme.badge(oferta.getEstado().toString(), ec);
        JLabel montoL  = Theme.label("$" + String.format("%,.0f", oferta.getMonto()), Theme.GOLD, 13, Font.BOLD);

        JPanel rightH = new JPanel(new FlowLayout(FlowLayout.RIGHT,6,0)); rightH.setOpaque(false);
        rightH.add(estadoL); rightH.add(montoL);

        header.add(ht, BorderLayout.CENTER);
        header.add(rightH, BorderLayout.EAST);

        // ── Messages area ─────────────────────────────────────
        messagesPanel = new JPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(Theme.BG_PANEL);
        messagesPanel.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));

        scrollPane = Theme.scroll(messagesPanel);

        // ── Input bar ─────────────────────────────────────────
        JPanel inputBar = new JPanel(new BorderLayout(10,0));
        inputBar.setBackground(Theme.BG_SIDEBAR);
        inputBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1,0,0,0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12,16,12,16)));

        inputArea = Theme.textArea();
        inputArea.setRows(2);
        inputArea.setBackground(Theme.BG_INPUT);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8,12,8,12)));
        // Ctrl+Enter to send
        inputArea.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode()==KeyEvent.VK_ENTER && e.isControlDown()) { e.consume(); doSend(); }
            }
        });

        JButton sendBtn = Theme.btnPrimary("Enviar");
        sendBtn.setPreferredSize(new Dimension(100, 60));
        sendBtn.addActionListener(e -> doSend());
        JLabel hint = Theme.label("Ctrl+Enter para enviar", Theme.TEXT_MUTED, 10, Font.PLAIN);
        hint.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel btnPanel = new JPanel(new BorderLayout(0,4)); btnPanel.setOpaque(false);
        btnPanel.add(sendBtn, BorderLayout.CENTER);
        btnPanel.add(hint, BorderLayout.SOUTH);

        inputBar.add(inputArea, BorderLayout.CENTER);
        inputBar.add(btnPanel,  BorderLayout.EAST);

        add(header,    BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(inputBar,  BorderLayout.SOUTH);
    }

    private void loadMessages() {
        messagesPanel.removeAll();
        List<Mensaje> msgs = ds.getMensajesDeOferta(oferta.getId());

        if (msgs.isEmpty()) {
            JLabel empty = Theme.label("Sé el primero en escribir. Esta conversación es privada y segura.", Theme.TEXT_MUTED, 12, Font.ITALIC);
            empty.setAlignmentX(CENTER_ALIGNMENT);
            empty.setBorder(BorderFactory.createEmptyBorder(30,0,0,0));
            messagesPanel.add(empty);
        } else {
            for (Mensaje m : msgs) {
                messagesPanel.add(messageBubble(m));
                messagesPanel.add(Box.createVerticalStrut(6));
            }
        }
        messagesPanel.revalidate(); messagesPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar sb = scrollPane.getVerticalScrollBar();
            sb.setValue(sb.getMaximum());
        });
    }

    private JPanel messageBubble(Mensaje m) {
        boolean mine = m.getRemitenteId()==myId;
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel bubble = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(mine ? new Color(50,40,10) : Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                if (mine) { g2.setColor(Theme.GOLD_DIM); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16); }
            }
        };
        bubble.setOpaque(false);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));

        JLabel senderL = Theme.label(mine?"Tú":m.getNombreRemitente(), mine? Theme.GOLD : Theme.INFO, 11, Font.BOLD);
        JTextArea textA = new JTextArea(m.getTexto());
        textA.setEditable(false); textA.setOpaque(false);
        textA.setForeground(Theme.TEXT_PRIMARY); textA.setFont(Theme.plain(13));
        textA.setLineWrap(true); textA.setWrapStyleWord(true);
        textA.setBorder(null);
        JLabel timeL = Theme.label(m.getFechaFormateada(), Theme.TEXT_MUTED, 10, Font.PLAIN);
        timeL.setAlignmentX(mine? RIGHT_ALIGNMENT : LEFT_ALIGNMENT);

        bubble.add(senderL);
        bubble.add(Box.createVerticalStrut(4));
        bubble.add(textA);
        bubble.add(Box.createVerticalStrut(4));
        bubble.add(timeL);

        int maxW = 360;
        bubble.setMaximumSize(new Dimension(maxW, Integer.MAX_VALUE));
        bubble.setPreferredSize(new Dimension(Math.min(maxW, 300), bubble.getPreferredSize().height));

        if (mine) { wrapper.add(bubble, BorderLayout.EAST); }
        else       { wrapper.add(bubble, BorderLayout.WEST); }
        return wrapper;
    }

    private void doSend() {
        String txt = inputArea.getText().trim();
        if (txt.isEmpty()) return;
        ds.enviarMensaje(otherId, oferta.getId(), txt);
        inputArea.setText("");
        loadMessages();
    }
}
