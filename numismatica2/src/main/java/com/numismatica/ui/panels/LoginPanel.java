package com.numismatica.ui.panels;

import com.numismatica.dao.DataStore;
import com.numismatica.model.Usuario;
import com.numismatica.ui.AppWindow;
import com.numismatica.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginPanel extends JPanel {
    private final AppWindow app;

    // Login fields
    private JTextField     loginEmail;
    private JPasswordField loginPass;

    // Register fields
    private JTextField     regNombre, regEmail;
    private JPasswordField regPass, regPass2;

    private JLabel errorLabel;
    private int    activeTab = 0; // 0=login 1=register

    public LoginPanel(AppWindow app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_APP);
        build();
    }

    private void build() {
        add(buildLeft(), BorderLayout.WEST);
        add(buildRight(), BorderLayout.CENTER);
    }

    // ── Left decorative panel ────────────────────────────────
    private JPanel buildLeft() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient bg
                GradientPaint gp = new GradientPaint(0,0, new Color(22,18,5), getWidth(), getHeight(), Theme.BG_APP);
                g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight());
                // Glow circles
                int cx = getWidth()/2, cy = getHeight()/2 - 30;
                for (int r = 200; r > 0; r -= 40) {
                    int alpha = (200-r)/10;
                    g2.setColor(new Color(212,175,55, alpha));
                    g2.fillOval(cx-r, cy-r, r*2, r*2);
                }
                // Coin
                g2.setColor(Theme.GOLD);
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(cx-55, cy-55, 110, 110);
                g2.setFont(new Font("Serif", Font.BOLD, 62));
                FontMetrics fm = g2.getFontMetrics();
                String c = "$"; int tx = cx - fm.stringWidth(c)/2;
                g2.drawString(c, tx, cy + fm.getAscent()/3);
                // Decorative lines
                g2.setColor(new Color(212,175,55,30));
                g2.setStroke(new BasicStroke(1));
                for (int i=0; i<8; i++) {
                    double angle = Math.PI*2*i/8;
                    int x1=(int)(cx+65*Math.cos(angle)), y1=(int)(cy+65*Math.sin(angle));
                    int x2=(int)(cx+90*Math.cos(angle)), y2=(int)(cy+90*Math.sin(angle));
                    g2.drawLine(x1,y1,x2,y2);
                }
                // Right border line
                g2.setColor(Theme.BORDER);
                g2.setStroke(new BasicStroke(1));
                g2.drawLine(getWidth()-1,0,getWidth()-1,getHeight());
            }
        };
        p.setPreferredSize(new Dimension(360, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(Box.createVerticalGlue());
        // Text at bottom left area
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        txt.setBorder(BorderFactory.createEmptyBorder(0,36,60,36));
        JLabel t1 = Theme.label("NuMisMática", Theme.GOLD, 28, Font.BOLD);
        JLabel t2 = Theme.label("Coleccionismo Numismático", Theme.TEXT_SECONDARY, 13, Font.PLAIN);
        JLabel t3 = Theme.label("Gestiona, exhibe y negocia tu colección", Theme.TEXT_MUTED, 12, Font.ITALIC);
        t1.setAlignmentX(LEFT_ALIGNMENT);
        t2.setAlignmentX(LEFT_ALIGNMENT);
        t3.setAlignmentX(LEFT_ALIGNMENT);
        txt.add(t1); txt.add(Box.createVerticalStrut(6));
        txt.add(t2); txt.add(Box.createVerticalStrut(4));
        txt.add(t3);
        p.add(txt);
        return p;
    }

    // ── Right form panel ─────────────────────────────────────
    private JPanel buildRight() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BG_APP);

        JPanel card = new JPanel();
        card.setBackground(Theme.BG_CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(400, 520));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(32,36,32,36)));

        // Tab switcher
        JPanel tabs = buildTabSwitcher();
        tabs.setAlignmentX(LEFT_ALIGNMENT);

        // Form container
        JPanel formContainer = new JPanel(new CardLayout());
        formContainer.setOpaque(false);
        formContainer.setAlignmentX(LEFT_ALIGNMENT);
        formContainer.add(buildLoginForm(), "login");
        formContainer.add(buildRegisterForm(), "register");

        // Error label
        errorLabel = Theme.label("", Theme.DANGER, 12, Font.PLAIN);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);

        // Demo hint
        JLabel demo = Theme.label("Demo: admin@numismatica.com / admin123", Theme.TEXT_MUTED, 10, Font.ITALIC);
        demo.setAlignmentX(LEFT_ALIGNMENT);

        card.add(tabs);
        card.add(Box.createVerticalStrut(24));
        card.add(formContainer);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(demo);

        outer.add(card);
        return outer;
    }

    private JPanel buildTabSwitcher() {
        JPanel p = new JPanel(new GridLayout(1,2,0,0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnLogin = tabBtn("Iniciar Sesión", true);
        JButton btnReg   = tabBtn("Registrarse",   false);

        btnLogin.addActionListener(e -> { activeTab=0; switchForm(p, btnLogin, btnReg); });
        btnReg.addActionListener(  e -> { activeTab=1; switchForm(p, btnReg, btnLogin); });

        p.add(btnLogin); p.add(btnReg);
        return p;
    }

    private JButton tabBtn(String text, boolean active) {
        JButton b = new JButton(text);
        b.setFont(Theme.bold(13));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setForeground(active ? Theme.GOLD : Theme.TEXT_MUTED);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,active?2:1,0, active? Theme.GOLD : Theme.BORDER),
                BorderFactory.createEmptyBorder(8,4,8,4)));
        return b;
    }

    private void switchForm(JPanel tabPanel, JButton active, JButton inactive) {
        active.setForeground(Theme.GOLD);
        active.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,2,0, Theme.GOLD),
                BorderFactory.createEmptyBorder(8,4,8,4)));
        inactive.setForeground(Theme.TEXT_MUTED);
        inactive.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0, Theme.BORDER),
                BorderFactory.createEmptyBorder(8,4,8,4)));
        // Find CardLayout parent
        Container parent = tabPanel.getParent();
        for (Component c : parent.getComponents()) {
            if (c instanceof JPanel) {
                CardLayout cl = (CardLayout) ((JPanel)c).getLayout();
                cl.show((JPanel)c, activeTab==0 ? "login" : "register");
                break;
            }
        }
        errorLabel.setText("");
    }

    private JPanel buildLoginForm() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        loginEmail = Theme.input("correo@ejemplo.com");
        loginPass  = Theme.passwordInput();
        loginEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btn = Theme.btnPrimary("Ingresar →");
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.addActionListener(e -> doLogin());
        loginPass.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if(e.getKeyCode()==KeyEvent.VK_ENTER) doLogin(); }
        });

        addField(p, "Correo electrónico", loginEmail);
        p.add(Box.createVerticalStrut(14));
        addField(p, "Contraseña", loginPass);
        p.add(Box.createVerticalStrut(22));
        p.add(btn);
        return p;
    }

    private JPanel buildRegisterForm() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        regNombre = Theme.input("Tu nombre completo");
        regEmail  = Theme.input("correo@ejemplo.com");
        regPass   = Theme.passwordInput();
        regPass2  = Theme.passwordInput();
        for (JComponent c : new JComponent[]{regNombre,regEmail,regPass,regPass2})
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btn = Theme.btnPrimary("Crear cuenta");
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.addActionListener(e -> doRegister());

        addField(p,"Nombre completo", regNombre);
        p.add(Box.createVerticalStrut(10));
        addField(p,"Correo electrónico", regEmail);
        p.add(Box.createVerticalStrut(10));
        addField(p,"Contraseña", regPass);
        p.add(Box.createVerticalStrut(10));
        addField(p,"Confirmar contraseña", regPass2);
        p.add(Box.createVerticalStrut(18));
        p.add(btn);
        return p;
    }

    private void addField(JPanel parent, String labelTxt, JComponent field) {
        JLabel l = Theme.label(labelTxt, Theme.TEXT_SECONDARY, 12, Font.PLAIN);
        l.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(l);
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
    }

    // ── Actions ───────────────────────────────────────────────
    private void doLogin() {
        String email = loginEmail.getText().trim();
        String pass  = new String(loginPass.getPassword());
        if (email.isEmpty() || pass.isEmpty()) { err("Completa todos los campos."); return; }
        Usuario u = DataStore.getInstance().login(email, pass);
        if (u == null) { err("Credenciales inválidas. Intenta de nuevo."); return; }
        DataStore.getInstance().setUsuarioActual(u);
        app.showMain();
    }

    private void doRegister() {
        String nombre = regNombre.getText().trim();
        String email  = regEmail.getText().trim();
        String pass   = new String(regPass.getPassword());
        String pass2  = new String(regPass2.getPassword());
        if (nombre.isEmpty()||email.isEmpty()||pass.isEmpty()) { err("Todos los campos son obligatorios."); return; }
        if (!email.contains("@")) { err("Ingresa un correo válido."); return; }
        if (pass.length()<6) { err("La contraseña debe tener al menos 6 caracteres."); return; }
        if (!pass.equals(pass2)) { err("Las contraseñas no coinciden."); return; }
        if (!DataStore.getInstance().registrar(nombre, email, pass)) { err("Ese correo ya está registrado."); return; }
        errorLabel.setForeground(Theme.SUCCESS);
        err("¡Cuenta creada! Ya puedes iniciar sesión.");
    }

    private void err(String msg) { errorLabel.setForeground(Theme.DANGER); errorLabel.setText(msg); }
}
