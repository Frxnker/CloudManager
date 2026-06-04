package com.cloudmanager.gui;

import com.cloudmanager.dao.ElementoDAO;
import com.cloudmanager.model.*;
import com.cloudmanager.ui.Theme;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Ventana Principal de CloudManager.
 * Gestiona la navegación, visualización de archivos y acciones del usuario.
 */
public class CloudManagerGUI extends JFrame {

    // Estado
    private final String usuario;
    private final int usuarioId;
    private final ElementoDAO dao;
    private final Path storageDir;
    private String seccionActual = "Todos los archivos";
    private Integer carpetaActualId = null; // null = raíz

    // Componentes UI
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JLabel statusLabel, seccionLabel;
    private JTextField searchField;
    private JPanel sidebarPanel, buttonsPanel, centerCard, breadcrumbPanel;

    // Formato de fecha para mostrar en la tabla
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Constructor principal. Configura la ventana y carga los datos iniciales.
     */
    public CloudManagerGUI(String usuario, int usuarioId) {
        super("CloudManager");
        this.usuario   = usuario;
        this.usuarioId = usuarioId;
        this.dao       = new ElementoDAO();
        this.storageDir = resolverStorage();
        
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        
        construir();
        recargar();
    }

    /**
     * Asegura que la carpeta 'storage' exista para guardar los archivos físicos.
     */
    private Path resolverStorage() {
        Path dir = Path.of("storage", String.valueOf(usuarioId)).toAbsolutePath();
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        return dir;
    }

    private void showComingSoon() {
        centerCard.removeAll();
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.bgWhite());
        
        JPanel msg = new JPanel();
        msg.setLayout(new BoxLayout(msg, BoxLayout.Y_AXIS));
        msg.setBackground(Theme.bgWhite());
        
        JLabel icon = new JLabel("🚀");
        icon.setFont(new Font("Segoe UI", Font.PLAIN, 64));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        
        JLabel title = new JLabel("Próximamente");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Theme.text());
        title.setAlignmentX(CENTER_ALIGNMENT);
        
        JLabel desc = new JLabel("La función de compartir está en proceso de desarrollo.");
        desc.setFont(Theme.F_MD);
        desc.setForeground(Theme.textMuted());
        desc.setAlignmentX(CENTER_ALIGNMENT);
        
        msg.add(icon);
        msg.add(Box.createVerticalStrut(16));
        msg.add(title);
        msg.add(Box.createVerticalStrut(8));
        msg.add(desc);
        
        p.add(msg);
        centerCard.add(p, BorderLayout.CENTER);
    }

    private void construir() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.bgWhite());
        
        add(sidebar(),   BorderLayout.WEST);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.bgWhite());
        mainPanel.add(topBar(),    BorderLayout.NORTH);
        
        centerCard = new JPanel(new BorderLayout());
        centerCard.setBackground(Theme.bgWhite());
        
        if (seccionActual.equals("Configuración")) showSettings();
        else if (seccionActual.equals("Compartir")) showComingSoon();
        else centerCard.add(content(), BorderLayout.CENTER);
        
        mainPanel.add(centerCard, BorderLayout.CENTER);
        mainPanel.add(statusBar(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
        
        revalidate();
        repaint();
    }

    private JPanel sidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(Theme.sidebarBg()); 
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        renderSidebar();
        return sidebarPanel;
    }

    // Crea un ítem de navegación para la barra lateral. Si 'active' es true, se resalta como sección actual.
    private void renderSidebar() {
        sidebarPanel.removeAll();
        
        JLabel sideTitle = new JLabel("CloudManager");
        sideTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sideTitle.setForeground(Theme.textWhite());
        sideTitle.setBorder(new EmptyBorder(32, 16, 32, 16));
        sideTitle.setAlignmentX(LEFT_ALIGNMENT);
        sidebarPanel.add(sideTitle);

        sidebarPanel.add(navItem("Todos los archivos", seccionActual.equals("Todos los archivos")));
        sidebarPanel.add(navItem("Favoritos", seccionActual.equals("Favoritos")));
        sidebarPanel.add(navItem("Recientes",  seccionActual.equals("Recientes")));
        sidebarPanel.add(navItem("Papelera",   seccionActual.equals("Papelera")));
        sidebarPanel.add(navItem("Compartir",  seccionActual.equals("Compartir")));
        
        sidebarPanel.add(Box.createVerticalStrut(20));
        sidebarPanel.add(navItem("Configuración",  seccionActual.equals("Configuración")));
        
        sidebarPanel.add(Box.createVerticalGlue());

        JLabel userLbl = new JLabel(usuario);
        userLbl.setFont(Theme.F_BOLD);
        userLbl.setForeground(Theme.textWhite());
        userLbl.setBorder(new EmptyBorder(0, 16, 4, 16));
        userLbl.setAlignmentX(LEFT_ALIGNMENT);
        
        JButton btnOut = linkButton("Cerrar sesión", new Color(180, 180, 180));
        btnOut.setFont(Theme.F_XS);
        btnOut.setBorder(new EmptyBorder(0, 16, 24, 16));
        btnOut.setAlignmentX(LEFT_ALIGNMENT);
        btnOut.addActionListener(e -> cerrarSesion());

        sidebarPanel.add(userLbl);
        sidebarPanel.add(btnOut);
    }

    // Crea un botón con apariencia de enlace para la barra lateral
    private JPanel navItem(String name, boolean active) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        item.setOpaque(true);
        Color activeBg = Theme.darkMode ? new Color(50, 50, 50) : new Color(60, 60, 60);
        item.setBackground(active ? activeBg : Theme.sidebarBg());
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel lbl = new JLabel(name);
        lbl.setFont(active ? Theme.F_BOLD : Theme.F_BASE);
        if (active) lbl.setForeground(Color.WHITE);
        else lbl.setForeground(Theme.darkMode ? new Color(200, 200, 200) : new Color(180, 180, 180));
        item.add(lbl);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                seccionActual = name;
                carpetaActualId = null; // Volver a raíz al cambiar de sección
                construir();
                if (!name.equals("Configuración")) recargar();
            }
            public void mouseEntered(MouseEvent e) { 
                if (!active) item.setBackground(Theme.darkMode ? new Color(40, 40, 40) : new Color(45, 45, 45)); 
            }
            public void mouseExited(MouseEvent e)  { if (!active) item.setBackground(Theme.sidebarBg()); }
        });
        return item;
    }
 
    // Crea un botón con estilo de acción para la barra superior
    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.bgWhite());
        bar.setBorder(new EmptyBorder(24, 24, 12, 24));

        searchField = new JTextField();
        searchField.setFont(Theme.F_BASE);
        searchField.setForeground(Theme.textMuted());
        searchField.setText("Buscar archivos…");
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.setBackground(Theme.bg());
        searchField.setCaretColor(Theme.text());
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.border(), 1),
            new EmptyBorder(5, 12, 5, 12)));
        
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Buscar archivos…")) {
                    searchField.setText(""); searchField.setForeground(Theme.text());
                }
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.borderFocus(), 1),
                    new EmptyBorder(5, 12, 5, 12)));
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Buscar archivos…"); searchField.setForeground(Theme.textMuted());
                }
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.border(), 1),
                    new EmptyBorder(5, 12, 5, 12)));
            }
        });
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { doSearch(); }
        });

        bar.add(searchField, BorderLayout.WEST);
        return bar;
    }

    // Realiza la búsqueda en la sección actual usando el texto del campo de búsqueda
    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.bgWhite());
        p.setBorder(new EmptyBorder(0, 24, 0, 24));

        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(Theme.bgWhite());
        header.setBorder(new EmptyBorder(12, 0, 12, 0));

        seccionLabel = new JLabel(seccionActual);
        seccionLabel.setFont(Theme.F_TITLE);
        seccionLabel.setForeground(Theme.text());

        buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(Theme.bgWhite());
        updateActionButtons();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        header.add(seccionLabel, gbc);

        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        header.add(buttonsPanel, gbc);

        // Barra de navegación (Breadcrumbs)
        breadcrumbPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        breadcrumbPanel.setBackground(Theme.bgWhite());
        renderBreadcrumbs();

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBackground(Theme.bgWhite());
        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(breadcrumbPanel, BorderLayout.SOUTH);

        p.add(topContainer, BorderLayout.NORTH);
        p.add(buildTable(), BorderLayout.CENTER);
        return p;
    }

    // Actualiza la barra de navegación (breadcrumbs) según la carpeta actual. Permite volver a la carpeta padre si no estamos en la raíz.
    private void renderBreadcrumbs() {
        breadcrumbPanel.removeAll();
        if (carpetaActualId == null) {
            breadcrumbPanel.add(new JLabel("Raíz"));
        } else {
            JButton btnBack = linkButton("← Volver", Theme.accent());
            btnBack.addActionListener(e -> {
                carpetaActualId = dao.getPadreId(carpetaActualId);
                recargar();
                renderBreadcrumbs();
            });
            breadcrumbPanel.add(btnBack);
            breadcrumbPanel.add(new JLabel(" / " + dao.getNombreCarpeta(carpetaActualId)));
        }
        breadcrumbPanel.revalidate();
        breadcrumbPanel.repaint();
    }

    // Muestra la sección de configuración con opciones para el usuario, como el modo oscuro. Las opciones se aplican inmediatamente al cambiar.
    private void showSettings() {
        centerCard.removeAll();
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.bgWhite());
        p.setBorder(new EmptyBorder(12, 24, 24, 24));

        JLabel title = new JLabel("Configuración");
        title.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);
        
        p.add(title);
        p.add(Box.createVerticalStrut(32));

        p.add(settingRow("Modo Oscuro", "Alternar entre tema claro y oscuro", () -> {
            Theme.darkMode = !Theme.darkMode;
            Theme.save();
            construir();
        }));

        centerCard.add(p, BorderLayout.CENTER);
    }

    // Crea una fila de configuración con un título, descripción y un botón para alternar la opción. El botón ejecuta la acción proporcionada en onToggle.
    private JPanel settingRow(String title, String desc, Runnable onToggle) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Theme.bgWhite());
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        row.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.border()),
            new EmptyBorder(15, 0, 15, 0)));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Theme.bgWhite());
        
        JLabel t = new JLabel(title); t.setFont(Theme.F_MD); t.setForeground(Theme.text());
        JLabel d = new JLabel(desc); d.setFont(Theme.F_SM); d.setForeground(Theme.textMuted());
        left.add(t); left.add(d);

        JButton btn = actionBtn(Theme.darkMode ? "Desactivar" : "Activar", 
                               Theme.accent(), Theme.textWhite(), e -> onToggle.run());
        
        row.add(left, BorderLayout.WEST);
        row.add(btn, BorderLayout.EAST);
        return row;
    }

    // Actualiza los botones de acción disponibles según la sección actual. En la papelera se muestran opciones de restaurar o eliminar permanentemente, mientras que en otras secciones se muestran opciones para subir, crear, renombrar o eliminar archivos.
    private void updateActionButtons() {
        if (buttonsPanel == null) return;
        buttonsPanel.removeAll();
        if (seccionActual.equals("Papelera")) {
            buttonsPanel.add(actionBtn("Restaurar", Theme.accent(), Theme.textWhite(), e -> doRestore()));
            buttonsPanel.add(actionBtn("Eliminar permanentemente", Theme.bgWhite(), Theme.accentDanger(), e -> doPermanentDelete()));
        } else if (!seccionActual.equals("Configuración")) {
            buttonsPanel.add(actionBtn("Subir", Theme.accent(), Theme.textWhite(), e -> doUpload()));
            buttonsPanel.add(secondaryBtn("Nuevo archivo", e -> doNewFile()));
            buttonsPanel.add(secondaryBtn("Nueva carpeta", e -> doNewFolder()));
            buttonsPanel.add(secondaryBtn("Favorito", e -> doToggleFavorite()));
            buttonsPanel.add(secondaryBtn("Renombrar", e -> doRename()));
            buttonsPanel.add(actionBtn("Mover a la papelera", Theme.bgWhite(), Theme.accentDanger(), e -> doDelete()));
        }
        buttonsPanel.revalidate();
        buttonsPanel.repaint();
    }

    // Construye la tabla de archivos con un modelo personalizado, renderizado para mejorar la apariencia y un listener para manejar los doble clics en las carpetas y navegar dentro de ellas.
    private JScrollPane buildTable() {
        String[] cols = {"ID", "ItemType", "Nombre", "Tipo", "Tamaño", "Fav", "Modificado"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modeloTabla);
        tabla.setFont(Theme.F_BASE);
        tabla.setRowHeight(42);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Theme.bgHover()); 
        tabla.setSelectionBackground(Theme.bgHover());
        tabla.setSelectionForeground(Theme.text());
        tabla.setBackground(Theme.bgWhite());
        tabla.setIntercellSpacing(new Dimension(0, 0));

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setForeground(Theme.text());
                if (isSelected) c.setBackground(Theme.bgHover());
                else c.setBackground(Theme.bgWhite());
                if (c instanceof JLabel) ((JLabel) c).setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        tabla.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int viewRow = tabla.getSelectedRow();
                    if (viewRow < 0) return;
                    int modelRow = tabla.convertRowIndexToModel(viewRow);
                    String type = (String) modeloTabla.getValueAt(modelRow, 1);
                    if (type.equals("FOLDER")) {
                        carpetaActualId = (int) modeloTabla.getValueAt(modelRow, 0);
                        recargar();
                        renderBreadcrumbs();
                    }
                }
            }
        });

        JTableHeader hdr = tabla.getTableHeader();
        hdr.setFont(Theme.F_BOLD);
        hdr.setBackground(Theme.bgWhite());
        hdr.setForeground(Theme.textMuted());
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.border()));
        hdr.setPreferredSize(new Dimension(0, 40));

        hideCol(0); hideCol(1);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(350);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(160);

        // Habilitar ordenación
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(sorter);

        // Comparador personalizado para el tamaño (Columna 4)
        sorter.setComparator(4, (o1, o2) -> {
            long s1 = parseSizeToLong((String) o1);
            long s2 = parseSizeToLong((String) o2);
            return Long.compare(s1, s2);
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.bgWhite());
        return scroll;
    }

    // Oculta una columna de la tabla (usada para almacenar el ID y tipo sin mostrarlo al usuario)
    private void hideCol(int col) {
        tabla.getColumnModel().getColumn(col).setMinWidth(0);
        tabla.getColumnModel().getColumn(col).setMaxWidth(0);
        tabla.getColumnModel().getColumn(col).setWidth(0);
    }

    // Actualiza la barra de estado con un mensaje personalizado
    private void recargar() {
        if (seccionActual.equals("Configuración")) return;
        poblarTabla(dao.listarSeccion(usuarioId, seccionActual, carpetaActualId));
    }

    // Llena la tabla con una lista de elementos. También actualiza el mensaje de estado para mostrar cuántos elementos hay y en qué carpeta o sección estamos.
    private void poblarTabla(List<Elemento> lista) {
        if (modeloTabla == null) return;
        modeloTabla.setRowCount(0);
        for (Elemento e : lista) {
            String itemType = (e instanceof Carpeta) ? "FOLDER" : "FILE";
            modeloTabla.addRow(new Object[]{
                e.getId(),
                itemType,
                e.getNombre(),
                e.getTipo(),
                e.getTamanoFormateado(),
                e.isFavorito() ? "F" : "",
                e.getFechaCreacion().format(FMT)
            });
        }
        
        String lugar = seccionActual;
        if (carpetaActualId != null) {
            lugar = dao.getNombreCarpeta(carpetaActualId);
        }
        status(lista.size() + " elementos en " + lugar);
    }

    // Actualiza el mensaje de estado en la barra inferior
    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.bgWhite());
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        statusLabel = new JLabel("Sistema listo");
        statusLabel.setFont(Theme.F_XS);
        statusLabel.setForeground(Theme.textMuted());
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    // Muestra un mensaje en la barra de estado
    private void doUpload() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File src = fc.getSelectedFile();
        String ext = "";
        int dot = src.getName().lastIndexOf('.');
        if (dot >= 0) ext = src.getName().substring(dot + 1).toLowerCase();

        Path dest = storageDir.resolve(src.getName());
        try { Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING); }
        catch (IOException ex) { warn("Fallo al copiar: " + ex.getMessage()); return; }

        dao.guardarArchivo(src.getName(), ext.isEmpty() ? "archivo" : ext, src.length(), usuarioId, carpetaActualId);
        recargar();
    }

    // Crea un nuevo archivo vacío con el nombre proporcionado por el usuario. El tipo se determina por la extensión del nombre. Luego se guarda en la base de datos y se recarga la vista.
    private void doNewFile() {
        String name = AlertDialog.showInput(this, "Nuevo archivo", "Introduce el nombre del archivo:", "");
        if (name == null || name.isBlank()) return;
        
        String ext = "archivo";
        int dot = name.lastIndexOf('.');
        if (dot >= 0) ext = name.substring(dot + 1).toLowerCase();

        Path path = storageDir.resolve(name);
        try { Files.createFile(path); }
        catch (IOException ex) { warn("Fallo al crear archivo: " + ex.getMessage()); return; }

        dao.guardarArchivo(name, ext, 0, usuarioId, carpetaActualId);
        recargar();
    }

    // Crea una nueva carpeta con el nombre proporcionado por el usuario. Luego se guarda en la base de datos y se recarga la vista.
    private void doNewFolder() {
        String name = AlertDialog.showInput(this, "Nueva carpeta", "Introduce el nombre de la carpeta:", "");
        if (name == null || name.isBlank()) return;
        dao.guardarCarpeta(name.strip(), usuarioId, carpetaActualId);
        recargar();
    }

    // Alterna el estado de favorito del elemento seleccionado. Si es una carpeta, se actualiza su estado de favorito en la base de datos. Si es un archivo, se hace lo mismo. Luego se recarga la vista para reflejar el cambio.
    private void doToggleFavorite() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tabla.convertRowIndexToModel(viewRow);
        
        int id = (int) modeloTabla.getValueAt(modelRow, 0);
        String type = (String) modeloTabla.getValueAt(modelRow, 1);
        boolean current = modeloTabla.getValueAt(modelRow, 5).equals("F");
        
        if (type.equals("FOLDER")) dao.setEstadoCarpeta(id, "favorito", !current, usuarioId);
        else dao.setEstadoArchivo(id, "favorito", !current, usuarioId);
        recargar();
    }

    // Permite renombrar el elemento seleccionado. Se muestra un diálogo para ingresar el nuevo nombre, y luego se actualiza en la base de datos según si es una carpeta o un archivo. Finalmente, se recarga la vista para mostrar el cambio.
    private void doRename() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tabla.convertRowIndexToModel(viewRow);
        
        int id = (int) modeloTabla.getValueAt(modelRow, 0);
        String type = (String) modeloTabla.getValueAt(modelRow, 1);
        String current = (String) modeloTabla.getValueAt(modelRow, 2);
        String newName = AlertDialog.showInput(this, "Renombrar", "Nuevo nombre para " + current + ":", current);
        if (newName == null || newName.isBlank()) return;
        
        if (type.equals("FOLDER")) dao.renombrarCarpeta(id, newName.strip(), usuarioId);
        else dao.renombrarArchivo(id, newName.strip(), usuarioId);
        recargar();
    }

    // Elimina el elemento seleccionado moviéndolo a la papelera. Si es una carpeta, se marca como eliminada en la base de datos y se desmarca como favorita. Si es un archivo, se hace lo mismo. Luego se recarga la vista para reflejar el cambio.
    private void doDelete() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tabla.convertRowIndexToModel(viewRow);
        
        int id = (int) modeloTabla.getValueAt(modelRow, 0);
        String type = (String) modeloTabla.getValueAt(modelRow, 1);
        
        if (type.equals("FOLDER")) {
            dao.setEstadoCarpeta(id, "eliminado", true, usuarioId);
            dao.setEstadoCarpeta(id, "favorito", false, usuarioId);
        } else {
            dao.setEstadoArchivo(id, "eliminado", true, usuarioId);
            dao.setEstadoArchivo(id, "favorito", false, usuarioId);
        }
        recargar();
    }

    // Restaura el elemento seleccionado desde la papelera. Si es una carpeta, se marca como no eliminada en la base de datos. Si es un archivo, se hace lo mismo. Luego se recarga la vista para reflejar el cambio.
    private void doRestore() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tabla.convertRowIndexToModel(viewRow);
        
        int id = (int) modeloTabla.getValueAt(modelRow, 0);
        String type = (String) modeloTabla.getValueAt(modelRow, 1);
        
        if (type.equals("FOLDER")) dao.setEstadoCarpeta(id, "eliminado", false, usuarioId);
        else dao.setEstadoArchivo(id, "eliminado", false, usuarioId);
        recargar();
    }

    // Elimina permanentemente el elemento seleccionado de la papelera. Si es una carpeta, se elimina físicamente de la base de datos. Si es un archivo, se hace lo mismo y además se elimina el archivo físico del almacenamiento. Luego se recarga la vista para reflejar el cambio.
    private void doPermanentDelete() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow < 0) return;
        int modelRow = tabla.convertRowIndexToModel(viewRow);
        
        int id = (int) modeloTabla.getValueAt(modelRow, 0);
        String type = (String) modeloTabla.getValueAt(modelRow, 1);
        String name = (String) modeloTabla.getValueAt(modelRow, 2);

        if (!AlertDialog.showConfirm(this, "¿Eliminar permanentemente este elemento?")) return;

        if (type.equals("FOLDER")) dao.eliminarCarpetaFisica(id, usuarioId);
        else {
            dao.eliminarArchivoFisico(id, usuarioId);
            try { Files.deleteIfExists(storageDir.resolve(name)); } catch (IOException ignored) {}
        }
        recargar();
    }

    // Realiza una búsqueda de archivos en la sección actual utilizando el texto ingresado en el campo de búsqueda. Si el campo está vacío o contiene el texto de placeholder, se recarga la vista normal. De lo contrario, se muestra solo los resultados que coinciden con la búsqueda.
    private void doSearch() {
        String q = searchField.getText();
        if (q.equals("Buscar archivos…") || q.isEmpty()) {
            recargar();
        } else {
            poblarTabla(dao.buscar(usuarioId, q));
        }
    }

    // Cierra la sesión actual y vuelve a la pantalla de inicio de sesión. Se muestra una confirmación antes de cerrar la sesión para evitar cierres accidentales.
    private void cerrarSesion() {
        if (AlertDialog.showConfirm(this, "¿Cerrar sesión?")) {
            new RegistroGUI().setVisible(true); dispose();
        }
    }

    // Crea un botón con estilo de acción personalizado. El botón cambia su apariencia al pasar el mouse por encima y ejecuta la acción proporcionada en el ActionListener cuando se hace clic.
    private JButton actionBtn(String text, Color bg, Color fg, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM);
        b.setBackground(bg);
        b.setForeground(fg);
        if (bg.equals(Theme.accent())) b.setForeground(Theme.textOnAccent());
        b.setOpaque(true); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        
        if (bg.equals(Theme.bgWhite())) {
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border(), 1),
                new EmptyBorder(7, 15, 7, 15)));
        } else b.setBorderPainted(false);

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (bg.equals(Theme.bgWhite())) b.setBackground(Theme.bgHover());
                else b.setBackground(bg.brighter());
            }
            public void mouseExited(MouseEvent e) { b.setBackground(bg); }
        });
        b.addActionListener(al);
        return b;
    }

    // Crea un botón secundario con estilo más sutil. Se utiliza para acciones menos importantes y tiene un fondo blanco con borde. El botón cambia su apariencia al pasar el mouse por encima y ejecuta la acción proporcionada en el ActionListener cuando se hace clic.
    private JButton secondaryBtn(String text, ActionListener al) {
        return actionBtn(text, Theme.bgWhite(), Theme.text(), al);
    }

    // Crea un botón con apariencia de enlace para acciones que no son primarias. El botón es transparente, sin borde, y cambia el cursor al pasar por encima para indicar que es clickeable. Se utiliza para acciones como "Volver" en los breadcrumbs o "Cerrar sesión" en la barra lateral.
    private JButton linkButton(String text, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM); b.setForeground(fg);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Muestra un mensaje de advertencia en un cuadro de diálogo modal. Se utiliza para informar al usuario sobre errores o situaciones que requieren atención.
    private void status(String msg) { 
        if (statusLabel != null) statusLabel.setText(msg); 
    }

    // Muestra un mensaje de advertencia en un cuadro de diálogo modal. Se utiliza para informar al usuario sobre errores o situaciones que requieren atención.
    private void warn(String msg) { 
        AlertDialog.showWarning(this, msg);
    }

    /**
     * Convierte una cadena de tamaño formateada (ej: "1.2 MB") de vuelta a bytes para poder ordenar numéricamente.
     */
    private long parseSizeToLong(String s) {
        if (s == null || s.isEmpty() || s.equals("-")) return 0;
        try {
            String clean = s.replace(",", ".");
            String[] parts = clean.trim().split(" ");
            double val = Double.parseDouble(parts[0]);
            if (parts.length < 2) return (long) val;
            
            String unit = parts[1].toUpperCase();
            if (unit.contains("GB")) return (long) (val * 1024 * 1024 * 1024);
            if (unit.contains("MB")) return (long) (val * 1024 * 1024);
            if (unit.contains("KB")) return (long) (val * 1024);
            return (long) val;
        } catch (Exception e) { return 0; }
    }
}