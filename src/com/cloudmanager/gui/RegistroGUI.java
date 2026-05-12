package com.cloudmanager.gui;

import com.cloudmanager.dao.UsuarioDAO;
import com.cloudmanager.ui.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pantalla de acceso al sistema (Login y Registro).
 * Utiliza un diseño de dos paneles: branding a la izquierda y formulario a la
 * derecha.
 */
public class RegistroGUI extends JFrame {

    // Estado actual del formulario (true = Login, false = Registro)
    private boolean modoLogin = true;
    private final UsuarioDAO dao = new UsuarioDAO();

    // Componentes de interfaz
    private JPanel rightPanel, formCard;
    private JTextField loginUser, regUser, regEmail;
    private JPasswordField loginPass, regPass, regPassConfirm;

    /**
     * Constructor: Inicializa la ventana con tamaño fijo y tema dinámico.
     */
    public RegistroGUI() {
        super("CloudManager - Bienvenido");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        initLayout();
    }

    /**
     * Configura la estructura principal de la ventana.
     */
    private void initLayout() {
        getContentPane().removeAll();
        setLayout(new GridLayout(1, 2));
        add(leftPanel()); // Panel de marca

        rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Theme.bgWhite());
        renderForm(); // Panel de formulario
        add(rightPanel);

        revalidate();
        repaint();
    }

    /**
     * Crea el panel lateral izquierdo con el logo y eslogan.
     */
    private JPanel leftPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.sidebarBg());
        p.setBorder(new EmptyBorder(60, 48, 60, 48));

        JLabel appName = new JLabel("CloudManager");
        appName.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        appName.setForeground(Theme.textWhite());
        appName.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("<html>Gestión de archivos,<br>simplificada.</html>");
        tagline.setFont(Theme.F_MD);
        tagline.setForeground(new Color(200, 200, 200));
        tagline.setAlignmentX(LEFT_ALIGNMENT);

        p.add(Box.createVerticalGlue());
        p.add(appName);
        p.add(Box.createVerticalStrut(12));
        p.add(tagline);
        p.add(Box.createVerticalGlue());

        JLabel ver = new JLabel("v0.9.5 Beta");
        ver.setFont(Theme.F_XS);
        ver.setForeground(new Color(120, 120, 120));
        ver.setAlignmentX(LEFT_ALIGNMENT);
        p.add(ver);
        return p;
    }

    /**
     * Dibuja los campos del formulario según si es Login o Registro.
     */
    private void renderForm() {
        rightPanel.removeAll();

        formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Theme.bgWhite());
        formCard.setBorder(new EmptyBorder(0, 48, 0, 48));

        String heading = modoLogin ? "Iniciar sesión" : "Crear cuenta";
        String switchLbl = modoLogin ? "¿No tienes cuenta? " : "¿Ya tienes una? ";
        String switchBtn = modoLogin ? "Regístrate" : "Inicia sesión";

        JLabel title = new JLabel(heading);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);

        JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        switchRow.setBackground(Theme.bgWhite());
        switchRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel switchText = new JLabel(switchLbl);
        switchText.setFont(Theme.F_SM);
        switchText.setForeground(Theme.textMuted());
        JButton switchAction = new JButton(switchBtn);
        switchAction.setFont(Theme.F_SM);
        switchAction.setForeground(Theme.accent());
        switchAction.setOpaque(false);
        switchAction.setContentAreaFilled(false);
        switchAction.setBorderPainted(false);
        switchAction.setFocusPainted(false);
        switchAction.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        switchAction.addActionListener(e -> {
            modoLogin = !modoLogin;
            renderForm();
        });
        switchRow.add(switchText);
        switchRow.add(switchAction);

        formCard.add(title);
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(switchRow);
        formCard.add(Box.createVerticalStrut(28));

        if (modoLogin) {
            loginUser = campo("Usuario o email");
            loginPass = campoPass("Contraseña");
            formCard.add(fieldGroup("Usuario", loginUser));
            formCard.add(Box.createVerticalStrut(14));
            formCard.add(fieldGroup("Contraseña", loginPass));
        } else {
            regUser = campo("Tu nombre de usuario");
            regEmail = campo("tu@email.com");
            regPass = campoPass("Contraseña (mín. 8 caracteres)");
            regPassConfirm = campoPass("Repetir contraseña");
            formCard.add(fieldGroup("Usuario", regUser));
            formCard.add(Box.createVerticalStrut(10));
            formCard.add(fieldGroup("Email", regEmail));
            formCard.add(Box.createVerticalStrut(10));
            formCard.add(fieldGroup("Contraseña", regPass));
            formCard.add(Box.createVerticalStrut(10));
            formCard.add(fieldGroup("Confirmar contraseña", regPassConfirm));
        }

        // Espacio antes del botón de submit
        formCard.add(Box.createVerticalStrut(24));

        JButton submit = submitButton(heading);
        submit.addActionListener(e -> {
            if (modoLogin)
                doLogin();
            else
                doRegistro();
        });
        formCard.add(submit);

        rightPanel.add(formCard);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // Lógica de Login y Registro
    private void doLogin() {
        String user = loginUser.getText().trim();
        String pass = new String(loginPass.getPassword());

        if (user.isEmpty() || user.equals("Usuario o email") || pass.isEmpty() || pass.equals("Contraseña")) {
            warn("Por favor, rellena todos los campos.");
            return;
        }

        int userId = dao.login(user, pass);
        if (userId < 0) {
            warn("Usuario o contraseña incorrectos.");
            return;
        }

        new CloudManagerGUI(user, userId).setVisible(true);
        dispose();
    }

    // Lógica de registro con validaciones básicas y manejo de errores
    private void doRegistro() {
        String user = regUser.getText().trim();
        String email = regEmail.getText().trim();
        String pass = new String(regPass.getPassword());
        String confirm = new String(regPassConfirm.getPassword());

        if (user.isEmpty() || user.equals("Tu nombre de usuario") || email.isEmpty() || email.equals("tu@email.com")) {
            warn("Por favor, rellena todos los campos.");
            return;
        }
        if (!pass.equals(confirm)) {
            warn("Las contraseñas no coinciden.");
            return;
        }
        if (pass.length() < 8) {
            warn("La contraseña debe tener al menos 8 caracteres.");
            return;
        }

        if (!dao.registrar(user, email, pass)) {
            warn("El nombre de usuario \"" + user + "\" ya está en uso.");
            return;
        }

        AlertDialog.showInfo(this, "¡Cuenta creada! Ya puedes iniciar sesión.");
        modoLogin = true;
        renderForm();
        loginUser.setText(user);
        loginUser.setForeground(Theme.text());
    }

    // Métodos auxiliares para crear campos con placeholder, botones estilizados y
    // mostrar advertencias
    private JPanel fieldGroup(String labelText, JComponent field) {
        
        // Agrupa un JLabel y un campo de entrada con estilos personalizados
        JPanel g = new JPanel();
        g.setLayout(new BoxLayout(g, BoxLayout.Y_AXIS));
        g.setBackground(Theme.bgWhite());
        g.setAlignmentX(LEFT_ALIGNMENT);

        // Etiqueta del campo con estilos personalizado
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(Theme.F_BOLD);
        lbl.setForeground(Theme.textMuted());
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        g.add(lbl);
        g.add(Box.createVerticalStrut(4));

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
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

    // Aplica estilos comunes a los campos de texto, incluyendo el comportamiento
    // del placeholder
    private void styleInput(JTextField f, String ph, boolean isPassword) {
        f.setFont(Theme.F_BASE);
        f.setBackground(Theme.bg());
        f.setForeground(Theme.text());
        f.setCaretColor(Theme.text());
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        Border normal = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border(), 1), new EmptyBorder(7, 10, 7, 10));
        Border focused = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.borderFocus(), 1), new EmptyBorder(7, 10, 7, 10));

        // Configuración inicial del campo con el placeholder
        f.setBorder(normal);
        f.setText(ph);
        f.setForeground(Theme.textMuted());
        if (isPassword) {
            ((JPasswordField) f).setEchoChar((char) 0);
        }

        // Comportamiento del placeholder al ganar o perder el foco
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(ph)
                        || String.valueOf(((isPassword) ? ((JPasswordField) f).getPassword() : "")).equals(ph)) {
                    f.setText("");
                    if (isPassword)
                        ((JPasswordField) f).setEchoChar('*');
                    f.setForeground(Theme.text());
                }
                f.setBorder(focused);
            }

            // Si el campo queda vacío al perder el foco, restaurar el placeholder
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    if (isPassword)
                        ((JPasswordField) f).setEchoChar((char) 0);
                    f.setText(ph);
                    f.setForeground(Theme.textMuted());
                }
                f.setBorder(normal);
            }
        });
    }

    // Crea un botón de acción con estilos personalizados
    private JButton submitButton(String text) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_BOLD);
        b.setBackground(Theme.accent());
        b.setForeground(Theme.textOnAccent());
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Muestra un mensaje de advertencia con el estilo del programa
    private void warn(String msg) {
        AlertDialog.showWarning(this, msg);
    }
}