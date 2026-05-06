import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class CloudManagerGUI extends JFrame {

    private final String usuarioActual;
    private JTable tablaArchivos;
    private DefaultTableModel modeloTabla;
    private JLabel lblRuta;
    private JTextField campoBusqueda;
    private JLabel lblEstado;

    public CloudManagerGUI(String usuario) {
        this.usuarioActual = usuario;
        configurarVentana();
        inicializarComponentes();
        cargarDatosEjemplo();
    }

    private void configurarVentana() {
        setTitle("CloudManager — " + usuarioActual);
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 500));
        getContentPane().setBackground(Theme.COLOR_FONDO);
        setLayout(new BorderLayout(0, 0));
    }

    private void inicializarComponentes() {
        add(crearTopBar(),    BorderLayout.NORTH);
        add(crearSidebar(),   BorderLayout.WEST);
        add(crearAreaCentral(), BorderLayout.CENTER);
        add(crearStatusBar(), BorderLayout.SOUTH);
    }

    // ─── TOP BAR ──────────────────────────────────────────────────────────────

    private JPanel crearTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Theme.COLOR_SIDEBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.COLOR_BORDE),
            new EmptyBorder(12, 20, 12, 20)
        ));

        // Logo
        JLabel logo = new JLabel("☁  CloudManager");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logo.setForeground(Theme.COLOR_ACENTO);

        // Buscador
        JPanel panelBusqueda = new JPanel(new BorderLayout(8, 0));
        panelBusqueda.setBackground(Theme.COLOR_INPUT);
        panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.COLOR_BORDE, 1),
            new EmptyBorder(6, 12, 6, 12)
        ));
        JLabel iconoBusqueda = new JLabel("🔍");
        iconoBusqueda.setFont(Theme.FONT_SMALL);
        campoBusqueda = new JTextField();
        campoBusqueda.setBorder(null);
        campoBusqueda.setBackground(Theme.COLOR_INPUT);
        campoBusqueda.setForeground(Theme.COLOR_TEXTO);
        campoBusqueda.setCaretColor(Theme.COLOR_ACENTO);
        campoBusqueda.setFont(Theme.FONT_INPUT);
        campoBusqueda.setPreferredSize(new Dimension(280, 24));
        campoBusqueda.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { filtrarTabla(); }
        });
        panelBusqueda.add(iconoBusqueda, BorderLayout.WEST);
        panelBusqueda.add(campoBusqueda, BorderLayout.CENTER);

        // Usuario
        JPanel panelUsuario = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelUsuario.setBackground(Theme.COLOR_SIDEBAR);
        JLabel lblUsuario = new JLabel("👤  " + usuarioActual);
        lblUsuario.setFont(Theme.FONT_BODY);
        lblUsuario.setForeground(Theme.COLOR_TEXTO_SUAVE);
        JButton btnSalir = crearBotonTexto("Cerrar sesión", Theme.COLOR_PELIGRO);
        btnSalir.addActionListener(e -> cerrarSesion());
        panelUsuario.add(lblUsuario);
        panelUsuario.add(btnSalir);

        bar.add(logo, BorderLayout.WEST);
        bar.add(panelBusqueda, BorderLayout.CENTER);
        bar.add(panelUsuario, BorderLayout.EAST);

        return bar;
    }

    // ─── SIDEBAR ──────────────────────────────────────────────────────────────

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.COLOR_SIDEBAR);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.COLOR_BORDE),
            new EmptyBorder(20, 12, 20, 12)
        ));
        sidebar.setPreferredSize(new Dimension(200, 0));

        String[][] secciones = {
            {"📁", "Mis archivos"},
            {"⭐", "Favoritos"},
            {"🕐", "Recientes"},
            {"🗑️", "Papelera"}
        };

        for (String[] seccion : secciones) {
            sidebar.add(crearItemSidebar(seccion[0], seccion[1]));
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(crearSeparadorSidebar("ALMACENAMIENTO"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(crearBarraAlmacenamiento());

        sidebar.add(Box.createVerticalGlue());

        return sidebar;
    }

    private JPanel crearItemSidebar(String icono, String texto) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        item.setBackground(Theme.COLOR_SIDEBAR);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        JLabel lblTexto = new JLabel(texto);
        lblTexto.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTexto.setForeground(Theme.COLOR_TEXTO);

        item.add(lblIcono);
        item.add(lblTexto);

        item.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { item.setBackground(Theme.COLOR_BORDE); }
            public void mouseExited(MouseEvent e)  { item.setBackground(Theme.COLOR_SIDEBAR); }
        });

        return item;
    }

    private JLabel crearSeparadorSidebar(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(Theme.COLOR_TEXTO_SUAVE);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 8, 0, 0));
        return lbl;
    }

    private JPanel crearBarraAlmacenamiento() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Theme.COLOR_SIDEBAR);
        panel.setBorder(new EmptyBorder(0, 8, 0, 8));

        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue(34);
        barra.setBackground(Theme.COLOR_BORDE);
        barra.setForeground(Theme.COLOR_ACENTO);
        barra.setBorderPainted(false);
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEspacio = new JLabel("3,4 GB de 15 GB usados");
        lblEspacio.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblEspacio.setForeground(Theme.COLOR_TEXTO_SUAVE);
        lblEspacio.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(barra);
        panel.add(Box.createVerticalStrut(6));
        panel.add(lblEspacio);
        return panel;
    }

    // ─── ÁREA CENTRAL ─────────────────────────────────────────────────────────

    private JPanel crearAreaCentral() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.COLOR_FONDO);
        mainPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        ShadowPanel panel = new ShadowPanel(new BorderLayout(0, 0), Theme.BORDER_RADIUS, 4);
        panel.setBackground(Theme.COLOR_SURFACE);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));

        panel.add(crearBarraAcciones(), BorderLayout.NORTH);
        panel.add(crearTablaArchivos(), BorderLayout.CENTER);

        mainPanel.add(panel, BorderLayout.CENTER);
        return mainPanel;
    }

    private JPanel crearBarraAcciones() {
        RoundedPanel barra = new RoundedPanel(new BorderLayout(0, 0), Theme.BORDER_RADIUS);
        barra.setBackground(Theme.COLOR_PANEL);
        barra.setBorder(new EmptyBorder(14, 16, 14, 16));

        // Ruta actual
        lblRuta = new JLabel("📁  Mis archivos");
        lblRuta.setFont(Theme.FONT_BODY);
        lblRuta.setForeground(Theme.COLOR_TEXTO);

        // Botones CRUD
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setBackground(Theme.COLOR_PANEL);

        JButton btnSubir    = crearBotonAccion("📤  Subir",         Theme.COLOR_ACENTO);
        JButton btnCarpeta  = crearBotonAccion("📁  Nueva carpeta", Theme.COLOR_PANEL);
        JButton btnRenombrar= crearBotonAccion("✏️  Renombrar",      Theme.COLOR_PANEL);
        JButton btnEliminar = crearBotonAccion("🗑️  Eliminar",       Theme.COLOR_PELIGRO);

        btnSubir.addActionListener(e -> accionSubir());
        btnCarpeta.addActionListener(e -> accionNuevaCarpeta());
        btnRenombrar.addActionListener(e -> accionRenombrar());
        btnEliminar.addActionListener(e -> accionEliminar());

        botones.add(btnCarpeta);
        botones.add(btnSubir);
        botones.add(btnRenombrar);
        botones.add(btnEliminar);

        barra.add(lblRuta, BorderLayout.WEST);
        barra.add(botones, BorderLayout.EAST);

        return barra;
    }

    private JScrollPane crearTablaArchivos() {
        String[] columnas = {"", "Nombre", "Tipo", "Tamaño", "Propietario", "Fecha de creación"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaArchivos = new JTable(modeloTabla) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(Theme.COLOR_FILA_SEL);
                } else {
                    c.setBackground(row % 2 == 0 ? Theme.COLOR_FILA_PAR : Theme.COLOR_FILA_IMPAR);
                }
                c.setForeground(Theme.COLOR_TEXTO);
                return c;
            }
        };

        tablaArchivos.setOpaque(false);
        tablaArchivos.setBackground(Theme.COLOR_FILA_PAR);
        tablaArchivos.setForeground(Theme.COLOR_TEXTO);
        tablaArchivos.setFont(Theme.FONT_BODY);
        tablaArchivos.setRowHeight(40);
        tablaArchivos.setShowGrid(false);
        tablaArchivos.setIntercellSpacing(new Dimension(0, 0));
        tablaArchivos.setSelectionBackground(Theme.COLOR_FILA_SEL);
        tablaArchivos.setSelectionForeground(Theme.COLOR_TEXTO);
        tablaArchivos.setFillsViewportHeight(true);
        tablaArchivos.getTableHeader().setBackground(Theme.COLOR_PANEL);
        tablaArchivos.getTableHeader().setForeground(Theme.COLOR_TEXTO_SUAVE);
        tablaArchivos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablaArchivos.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.COLOR_BORDE)
        );

        // Anchos columnas
        tablaArchivos.getColumnModel().getColumn(0).setPreferredWidth(30);   // icono
        tablaArchivos.getColumnModel().getColumn(0).setMaxWidth(40);
        tablaArchivos.getColumnModel().getColumn(1).setPreferredWidth(280);  // nombre
        tablaArchivos.getColumnModel().getColumn(2).setPreferredWidth(100);  // tipo
        tablaArchivos.getColumnModel().getColumn(3).setPreferredWidth(80);   // tamaño
        tablaArchivos.getColumnModel().getColumn(4).setPreferredWidth(120);  // propietario
        tablaArchivos.getColumnModel().getColumn(5).setPreferredWidth(150);  // fecha

        JScrollPane scroll = new JScrollPane(tablaArchivos);
        scroll.setBackground(Theme.COLOR_SURFACE);
        scroll.getViewport().setBackground(Theme.COLOR_PANEL);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.COLOR_BORDE));

        return scroll;
    }

    // ─── STATUS BAR ───────────────────────────────────────────────────────────

    private JPanel crearStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.COLOR_SIDEBAR);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.COLOR_BORDE),
            new EmptyBorder(6, 20, 6, 20)
        ));

        lblEstado = new JLabel("Listo");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEstado.setForeground(Theme.COLOR_TEXTO_SUAVE);

        JLabel lblVersion = new JLabel("CloudManager v1.0");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblVersion.setForeground(Theme.COLOR_TEXTO_SUAVE);

        bar.add(lblEstado,  BorderLayout.WEST);
        bar.add(lblVersion, BorderLayout.EAST);

        return bar;
    }

    // ─── DATOS DE EJEMPLO ─────────────────────────────────────────────────────

    private void cargarDatosEjemplo() {
        Object[][] datos = {
            {"📁", "Documentos",        "Carpeta",   "—",       usuarioActual, "01/04/2026"},
            {"📁", "Imágenes",           "Carpeta",   "—",       usuarioActual, "01/04/2026"},
            {"📄", "Proyecto_Final.pdf", "PDF",       "2,4 MB",  usuarioActual, "20/04/2026"},
            {"📝", "Apuntes.docx",       "Word",      "512 KB",  usuarioActual, "22/04/2026"},
            {"📊", "Notas.xlsx",         "Excel",     "128 KB",  usuarioActual, "23/04/2026"},
            {"🔗", "Drive compartido",   "Enlace",    "—",       "Compartido",  "10/03/2026"},
            {"🖼️", "foto_viaje.jpg",     "Imagen",    "3,1 MB",  usuarioActual, "15/04/2026"},
        };
        for (Object[] fila : datos) modeloTabla.addRow(fila);
        actualizarEstado();
    }

    // ─── ACCIONES CRUD ────────────────────────────────────────────────────────

    private void accionSubir() {
        JFileChooser chooser = new JFileChooser();
        int resultado = chooser.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            String nombre = chooser.getSelectedFile().getName();
            String ext    = nombre.contains(".") ? nombre.substring(nombre.lastIndexOf('.') + 1).toUpperCase() : "Archivo";
            long bytes    = chooser.getSelectedFile().length();
            String tam    = formatearTamaño(bytes);
            modeloTabla.addRow(new Object[]{"📄", nombre, ext, tam, usuarioActual, java.time.LocalDate.now().toString()});
            // TODO: GestorArchivos.subirArchivo(chooser.getSelectedFile())
            setEstado("Archivo subido: " + nombre);
            actualizarEstado();
        }
    }

    private void accionNuevaCarpeta() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la carpeta:", "Nueva carpeta", JOptionPane.PLAIN_MESSAGE);
        if (nombre != null && !nombre.trim().isEmpty()) {
            modeloTabla.addRow(new Object[]{"📁", nombre.trim(), "Carpeta", "—", usuarioActual, java.time.LocalDate.now().toString()});
            // TODO: ElementoDAO.crearCarpeta(nombre)
            setEstado("Carpeta creada: " + nombre.trim());
            actualizarEstado();
        }
    }

    private void accionRenombrar() {
        int fila = tablaArchivos.getSelectedRow();
        if (fila == -1) { mostrarError("Selecciona un elemento para renombrar."); return; }
        String nombreActual = modeloTabla.getValueAt(fila, 1).toString();
        String nuevoNombre  = JOptionPane.showInputDialog(this, "Nuevo nombre:", nombreActual);
        if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            modeloTabla.setValueAt(nuevoNombre.trim(), fila, 1);
            // TODO: ElementoDAO.renombrar(id, nuevoNombre)
            setEstado("Renombrado a: " + nuevoNombre.trim());
        }
    }

    private void accionEliminar() {
        int fila = tablaArchivos.getSelectedRow();
        if (fila == -1) { mostrarError("Selecciona un elemento para eliminar."); return; }
        String nombre = modeloTabla.getValueAt(fila, 1).toString();
        int confirm   = JOptionPane.showConfirmDialog(this,
            "¿Eliminar \"" + nombre + "\"?", "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            modeloTabla.removeRow(fila);
            // TODO: ElementoDAO.eliminar(id) + GestorArchivos.eliminarFisico(ruta)
            setEstado("Eliminado: " + nombre);
            actualizarEstado();
        }
    }

    private void filtrarTabla() {
        String filtro = campoBusqueda.getText().toLowerCase().trim();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tablaArchivos.setRowSorter(sorter);
        if (filtro.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + filtro, 1, 2));
        }
    }

    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Cerrar sesión?", "Cerrar sesión",
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new RegistroGUI().setVisible(true);
            this.dispose();
        }
    }

    // ─── UTILIDADES ───────────────────────────────────────────────────────────

    private JButton crearBotonAccion(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Theme.COLOR_TEXTO);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setFont(Theme.FONT_BODY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton crearBotonTexto(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(Theme.FONT_SMALL);
        btn.setForeground(color);
        btn.setBackground(Theme.COLOR_SIDEBAR);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(color.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(color);
            }
        });
        return btn;
    }

    private String formatearTamaño(long bytes) {
        if (bytes < 1024)           return bytes + " B";
        if (bytes < 1024 * 1024)    return String.format("%.0f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }

    private void actualizarEstado() {
        int total = modeloTabla.getRowCount();
        lblEstado.setText(total + " elemento" + (total != 1 ? "s" : ""));
    }

    private void setEstado(String msg) {
        lblEstado.setText(msg);
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}