import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class RegistroGUI extends JFrame {

    private JTabbedPane tabbedPane;

    // Login
    private JTextField loginUsuarioField;
    private JPasswordField loginPasswordField;

    // Registro
    private JTextField regUsuarioField;
    private JTextField regEmailField;
    private JPasswordField regPasswordField;
    private JPasswordField regConfirmPasswordField;

    public RegistroGUI() {
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("CloudManager");
        setSize(500, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Theme.COLOR_FONDO);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Theme.COLOR_FONDO);

        ShadowPanel card = new ShadowPanel(new BorderLayout(0, 0), Theme.BORDER_RADIUS, 4);
        card.setBackground(Theme.COLOR_PANEL);
        card.setBorder(new EmptyBorder(40, 35, 40, 35));
        card.setPreferredSize(new Dimension(420, 540));

        JPanel headerPanel = crearHeader();
        card.add(headerPanel, BorderLayout.NORTH);

        tabbedPane = crearTabbedPane();
        card.add(tabbedPane, BorderLayout.CENTER);

        container.add(card);
        add(container, BorderLayout.CENTER);
    }

    private JPanel crearHeader() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.COLOR_PANEL);
        panel.setBorder(new EmptyBorder(0, 0, 28, 0));

        // Icono/Logo
        JLabel iconoLabel = new JLabel("☁️", SwingConstants.CENTER);
        iconoLabel.setFont(Theme.FONT_ICONO);
        iconoLabel.setForeground(Theme.COLOR_ACENTO);
        iconoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tituloLabel = new JLabel("CloudManager");
        tituloLabel.setFont(Theme.FONT_TITULO);
        tituloLabel.setForeground(Theme.COLOR_TEXTO);
        tituloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtituloLabel = new JLabel("Gestor de archivos en la nube");
        subtituloLabel.setFont(Theme.FONT_SUBTITULO);
        subtituloLabel.setForeground(Theme.COLOR_TEXTO_SUAVE);
        subtituloLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(iconoLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(tituloLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtituloLabel);

        return panel;
    }

    private JTabbedPane crearTabbedPane() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.COLOR_PANEL);
        tabs.setForeground(Theme.COLOR_TEXTO);
        tabs.setFont(Theme.FONT_TAB);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        UIManager.put("TabbedPane.selected", Theme.COLOR_PANEL);
        UIManager.put("TabbedPane.background", Theme.COLOR_PANEL);
        UIManager.put("TabbedPane.foreground", Theme.COLOR_TEXTO);

        tabs.addTab("Iniciar Sesión", crearPanelLogin());
        tabs.addTab("Registrarse", crearPanelRegistro());

        return tabs;
    }

    // ─── PANEL LOGIN ──────────────────────────────────────────────────────────

    private JPanel crearPanelLogin() {
        ShadowPanel panel = new ShadowPanel(Theme.BORDER_RADIUS, 3);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.COLOR_SURFACE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        loginUsuarioField   = crearCampoTexto("Usuario o email");
        loginPasswordField  = crearCampoPassword("Contraseña");

        JButton btnLogin = crearBoton("Iniciar Sesión", Theme.COLOR_ACENTO);
        btnLogin.addActionListener(e -> accionLogin());

        JLabel lblOlvido = new JLabel("¿Olvidaste tu contraseña?");
        lblOlvido.setFont(Theme.FONT_SMALL);
        lblOlvido.setForeground(Theme.COLOR_ACENTO);
        lblOlvido.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblOlvido.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panel.add(crearEtiquetaCampo("Usuario"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(loginUsuarioField);
        panel.add(Box.createVerticalStrut(18));
        panel.add(crearEtiquetaCampo("Contraseña"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(loginPasswordField);
        panel.add(Box.createVerticalStrut(28));
        panel.add(btnLogin);
        panel.add(Box.createVerticalStrut(16));
        panel.add(lblOlvido);

        return panel;
    }

    // ─── PANEL REGISTRO ───────────────────────────────────────────────────────

    private JPanel crearPanelRegistro() {
        ShadowPanel panel = new ShadowPanel(Theme.BORDER_RADIUS, 3);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.COLOR_SURFACE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        regUsuarioField        = crearCampoTexto("Nombre de usuario");
        regEmailField          = crearCampoTexto("correo@ejemplo.com");
        regPasswordField       = crearCampoPassword("Mínimo 8 caracteres");
        regConfirmPasswordField = crearCampoPassword("Repite la contraseña");

        JButton btnRegistrar = crearBoton("Crear cuenta", Theme.COLOR_ACENTO2);
        btnRegistrar.addActionListener(e -> accionRegistro());

        panel.add(crearEtiquetaCampo("Usuario"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(regUsuarioField);
        panel.add(Box.createVerticalStrut(14));
        panel.add(crearEtiquetaCampo("Email"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(regEmailField);
        panel.add(Box.createVerticalStrut(14));
        panel.add(crearEtiquetaCampo("Contraseña"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(regPasswordField);
        panel.add(Box.createVerticalStrut(14));
        panel.add(crearEtiquetaCampo("Confirmar contraseña"));
        panel.add(Box.createVerticalStrut(6));
        panel.add(regConfirmPasswordField);
        panel.add(Box.createVerticalStrut(24));
        panel.add(btnRegistrar);

        return panel;
    }

    // ─── COMPONENTES REUTILIZABLES ────────────────────────────────────────────

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(Theme.FONT_ETIQUETA);
        label.setForeground(Theme.COLOR_TEXTO_SUAVE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField crearCampoTexto(String placeholder) {
        JTextField field = new JTextField(placeholder) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() || getText().equals(placeholder)) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(Theme.COLOR_TEXTO_SUAVE);
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 12, getHeight() / 2 + 5);
                    g2.dispose();
                }
            }
        };
        estilizarCampo(field);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) field.setText("");
                field.setForeground(Theme.COLOR_TEXTO);
            }
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Theme.COLOR_TEXTO_SUAVE);
                }
            }
        });
        field.setText(placeholder);
        field.setForeground(Theme.COLOR_TEXTO_SUAVE);
        return field;
    }

    private JPasswordField crearCampoPassword(String placeholder) {
        JPasswordField field = new JPasswordField();
        estilizarCampo(field);
        field.setEchoChar((char) 0);
        field.setText(placeholder);
        field.setForeground(Theme.COLOR_TEXTO_SUAVE);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (String.valueOf(field.getPassword()).equals(placeholder)) {
                    field.setText("");
                    field.setEchoChar('●');
                    field.setForeground(Theme.COLOR_TEXTO);
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getPassword().length == 0) {
                    field.setEchoChar((char) 0);
                    field.setText(placeholder);
                    field.setForeground(Theme.COLOR_TEXTO_SUAVE);
                }
            }
        });
        return field;
    }

    private void estilizarCampo(JTextField field) {
        field.setBackground(Theme.COLOR_INPUT);
        field.setForeground(Theme.COLOR_TEXTO);
        field.setCaretColor(Theme.COLOR_ACENTO);
        field.setFont(Theme.FONT_INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.COLOR_BORDE, 1, true),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.COLOR_BORDE_FOCUS, 2, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.COLOR_BORDE, 1, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
                ));
            }
        });
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isRollover()) {
                    GradientPaint gradient = new GradientPaint(0, 0, color.brighter(), 
                                                              0, getHeight(), color);
                    g2.setPaint(gradient);
                } else {
                    GradientPaint gradient = new GradientPaint(0, 0, color, 
                                                              0, getHeight(), new Color(color.getRed() - 10, color.getGreen() - 10, color.getBlue() - 10));
                    g2.setPaint(gradient);
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setFont(Theme.FONT_BOTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ─── ACCIONES ─────────────────────────────────────────────────────────────

    private void accionLogin() {
        String usuario  = loginUsuarioField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        // TODO: Conectar con UsuarioDAO para validar credenciales
        if (usuario.isEmpty() || usuario.equals("Usuario o email") ||
            password.isEmpty() || password.equals("Contraseña")) {
            mostrarError("Por favor, rellena todos los campos.");
            return;
        }

        // Simulación login correcto — sustituir por llamada al DAO
        abrirCloudManager(usuario);
    }

    private void accionRegistro() {
        String usuario   = regUsuarioField.getText().trim();
        String email     = regEmailField.getText().trim();
        String password  = new String(regPasswordField.getPassword());
        String confirm   = new String(regConfirmPasswordField.getPassword());

        // Validaciones básicas
        if (usuario.isEmpty() || usuario.equals("Nombre de usuario") ||
            email.isEmpty()   || email.equals("correo@ejemplo.com") ||
            password.equals("Mínimo 8 caracteres") || confirm.equals("Repite la contraseña")) {
            mostrarError("Por favor, rellena todos los campos.");
            return;
        }
        if (!password.equals(confirm)) {
            mostrarError("Las contraseñas no coinciden.");
            return;
        }
        if (password.length() < 8) {
            mostrarError("La contraseña debe tener al menos 8 caracteres.");
            return;
        }

        // TODO: Conectar con UsuarioDAO para guardar en BD
        JOptionPane.showMessageDialog(this,
            "¡Cuenta creada correctamente! Ya puedes iniciar sesión.",
            "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);

        tabbedPane.setSelectedIndex(0);
    }

    private void abrirCloudManager(String usuario) {
        CloudManagerGUI ventanaPrincipal = new CloudManagerGUI(usuario);
        ventanaPrincipal.setVisible(true);
        this.dispose();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }
}