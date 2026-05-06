package com.cloudmanager.gui;

import com.cloudmanager.ui.Theme;
import com.cloudmanager.dao.UsuarioDAO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pantalla de autenticación.
 * Estructura: ventana dividida en dos mitades.
 *   · Izquierda — panel oscuro con branding
 *   · Derecha   — formulario de login / registro
 */
public class RegistroGUI extends JFrame {

    // ── Estado ──────────────────────────────────────────────────────────────
    private boolean modoLogin = true;
    private final UsuarioDAO dao = new UsuarioDAO();

    // ── Campos login ────────────────────────────────────────────────────────
    private JTextField    loginUser;
    private JPasswordField loginPass;

    // ── Campos registro ─────────────────────────────────────────────────────
    private JTextField    regUser, regEmail;
    private JPasswordField regPass, regPassConfirm;

    // ── Panel derecho (se reconstruye al cambiar modo) ──────────────────────
    private JPanel rightPanel;
    private JPanel formCard;   // área intercambiable dentro de rightPanel

    // ─────────────────────────────────────────────────────────────────────────

    public RegistroGUI() {
        super("CloudManager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 460);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);
        setResizable(false);

        setLayout(new GridLayout(1, 2));
        add(leftPanel());

        rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Theme.BG_WHITE);
        renderForm();          // llena formCard por primera vez
        add(rightPanel);
    }

    // ── Panel izquierdo (branding) ────────────────────────────────────────

    private JPanel leftPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.ACCENT);        // negro/casi negro
        p.setBorder(new EmptyBorder(60, 48, 60, 48));

        JLabel appName = new JLabel("CloudManager");
        appName.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        appName.setForeground(Theme.TEXT_WHITE);
        appName.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html>File management,<br>simplified.</html>");
        tagline.setFont(Theme.F_MD);
        tagline.setForeground(new Color(200, 200, 200));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        p.add(Box.createVerticalGlue());
        p.add(appName);
        p.add(Box.createVerticalStrut(12));
        p.add(tagline);
        p.add(Box.createVerticalGlue());

        // Línea inferior — versión
        JLabel ver = new JLabel("v1.0");
        ver.setFont(Theme.F_XS);
        ver.setForeground(new Color(120, 120, 120));
        ver.setAlignmentX(LEFT_ALIGNMENT);
        p.add(ver);
        return p;
    }

    // ── Panel derecho (formulario) ─────────────────────────────────────────

    /**
     * Reconstruye el contenido del panel derecho según modoLogin.
     */
    private void renderForm() {
        rightPanel.removeAll();

        formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Theme.BG_WHITE);
        formCard.setBorder(new EmptyBorder(0, 48, 0, 48));

        // ── Encabezado del formulario
        String heading  = modoLogin ? "Sign in"       : "Create account";
        String switchLbl= modoLogin ? "No account? " : "Already have one? ";
        String switchBtn= modoLogin ? "Register"      : "Sign in";

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        // Alternancia login / registro
        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setBackground(Theme.BG_WHITE);
        switchRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel switchText = new JLabel(switchLbl);
        switchText.setFont(Theme.F_SM);
        switchText.setForeground(Theme.TEXT_MUTED);
        JButton switchAction = new JButton(switchBtn);
        switchAction.setFont(Theme.F_SM);
        switchAction.setForeground(Theme.ACCENT);
        switchAction.setOpaque(false);
        switchAction.setContentAreaFilled(false);
        switchAction.setBorderPainted(false);
        switchAction.setFocusPainted(false);
        switchAction.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchAction.addActionListener(e -> { modoLogin = !modoLogin; renderForm(); });
        switchRow.add(switchText);
        switchRow.add(switchAction);

        formCard.add(title);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(switchRow);
        formCard.add(Box.createVerticalStrut(28));

        // ── Campos específicos del modo
        if (modoLogin) {
            loginUser = campo("Username or email");
            loginPass = campoPass("Password");
            formCard.add(fieldGroup("Username", loginUser));
            formCard.add(Box.createVerticalStrut(14));
            formCard.add(fieldGroup("Password", loginPass));
        } else {
            regUser        = campo("Your username");
            regEmail       = campo("your@email.com");
            regPass        = campoPass("Password (min. 8 characters)");
            regPassConfirm = campoPass("Repeat password");
            formCard.add(fieldGroup("Username",         regUser));
            formCard.add(Box.createVerticalStrut(10));
            formCard.add(fieldGroup("Email",            regEmail));
            formCard.add(Box.createVerticalStrut(10));
            formCard.add(fieldGroup("Password",         regPass));
            formCard.add(Box.createVerticalStrut(10));
            formCard.add(fieldGroup("Confirm password", regPassConfirm));
        }

        formCard.add(Box.createVerticalStrut(24));

        // ── Botón principal
        String btnText = modoLogin ? "Sign in" : "Create account";
        JButton submit = submitButton(btnText);
        submit.addActionListener(e -> { if (modoLogin) doLogin(); else doRegistro(); });
        formCard.add(submit);

        rightPanel.add(formCard);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // ── Helpers de campo ──────────────────────────────────────────────────

    /**
     * Bloque: label encima + campo debajo, alineado a la izquierda.
     */
    private JPanel fieldGroup(String labelText, JComponent field) {
        JPanel g = new JPanel();
        g.setLayout(new BoxLayout(g, BoxLayout.Y_AXIS));
        g.setBackground(Theme.BG_WHITE);
        g.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.F_BOLD);
        lbl.setForeground(Theme.TEXT_MUTED);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        g.add(lbl);
        g.add(Box.createVerticalStrut(4));
        g.add(field);
        return g;
    }

    private JTextField campo(String placeholder) {
        JTextField f = new JTextField();
        styleInput(f, placeholder, false);
        return f;
    }

    private JPasswordField campoPass(String placeholder) {
        JPasswordField f = new JPasswordField();
        styleInput(f, placeholder, true);
        return f;
    }

    private void styleInput(JTextField f, String ph, boolean isPassword) {
        f.setFont(Theme.F_BASE);
        f.setBackground(Theme.BG_WHITE);
        f.setCaretColor(Theme.TEXT);
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        Border normal = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(7, 10, 7, 10));
        Border focused = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_FOCUS, 1),
            new EmptyBorder(7, 10, 7, 10));

        f.setBorder(normal);

        if (isPassword) {
            JPasswordField pf = (JPasswordField) f;
            pf.setEchoChar((char) 0);
            pf.setText(ph);
            pf.setForeground(Theme.TEXT_MUTED);
            pf.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (String.valueOf(pf.getPassword()).equals(ph)) {
                        pf.setText(""); pf.setEchoChar('*'); pf.setForeground(Theme.TEXT);
                    }
                    pf.setBorder(focused);
                }
                public void focusLost(FocusEvent e) {
                    if (pf.getPassword().length == 0) {
                        pf.setEchoChar((char) 0); pf.setText(ph); pf.setForeground(Theme.TEXT_MUTED);
                    }
                    pf.setBorder(normal);
                }
            });
        } else {
            f.setText(ph);
            f.setForeground(Theme.TEXT_MUTED);
            f.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) {
                    if (f.getText().equals(ph)) { f.setText(""); f.setForeground(Theme.TEXT); }
                    f.setBorder(focused);
                }
                public void focusLost(FocusEvent e) {
                    if (f.getText().isEmpty()) { f.setText(ph); f.setForeground(Theme.TEXT_MUTED); }
                    f.setBorder(normal);
                }
            });
        }
    }

    private JButton submitButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_BOLD);
        b.setBackground(Theme.ACCENT);
        b.setForeground(Theme.TEXT_WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(Theme.ACCENT.darker()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(Theme.ACCENT); }
        });
        return b;
    }

    // ── Acciones ──────────────────────────────────────────────────────────

    private void doLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());

        // Validación de campos vacíos / placeholder
        if (user.isEmpty() || user.equals("Username or email") ||
            pass.isEmpty() || pass.equals("Password")) {
            warn("Please fill in all fields."); return;
        }

        // Verificar credenciales
        if (!dao.login(user, pass)) {
            warn("Incorrect username or password.");
            loginPass.setText("");
            loginPass.setEchoChar((char) 0);
            loginPass.setText("Password");
            loginPass.setForeground(Theme.TEXT_MUTED);
            return;
        }

        // Credenciales correctas — abrir ventana principal
        new CloudManagerGUI(user).setVisible(true);
        dispose();
    }

    private void doRegistro() {
        String user    = regUser.getText().trim();
        String email   = regEmail.getText().trim();
        String pass    = new String(regPass.getPassword());
        String confirm = new String(regPassConfirm.getPassword());

        // Validación de campos vacíos / placeholder
        if (user.isEmpty()  || user.equals("Your username") ||
            email.isEmpty() || email.equals("your@email.com") ||
            pass.equals("Password (min. 8 characters)") ||
            confirm.equals("Repeat password")) {
            warn("Please fill in all fields."); return;
        }
        if (!pass.equals(confirm)) { warn("Passwords do not match."); return; }
        if (pass.length() < 8)    { warn("Password must be at least 8 characters."); return; }

        // Intentar registro
        if (!dao.registrar(user, email, pass)) {
            warn("The username \"" + user + "\" is already taken. Choose another."); return;
        }

        // Registro exitoso → volver al login con el nombre prellenado
        JOptionPane.showMessageDialog(this,
            "Account created successfully! You can now sign in.",
            "Welcome", JOptionPane.INFORMATION_MESSAGE);
        modoLogin = true;
        renderForm();
        // Prellenar el campo de usuario con el recién registrado
        loginUser.setText(user);
        loginUser.setForeground(Theme.TEXT);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.WARNING_MESSAGE);
    }
}