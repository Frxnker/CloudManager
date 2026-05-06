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
 * Ventana principal del gestor de archivos.
 * Estética minimalista alineada con RegistroGUI.
 */
public class CloudManagerGUI extends JFrame {

    // ── Estado ────────────────────────────────────────────────────────────────
    private final String usuario;
    private final int usuarioId;
    private final ElementoDAO dao;
    private final Path storageDir;
    private String seccionActual = "All files";

    // ── Tabla ─────────────────────────────────────────────────────────────────
    private DefaultTableModel modeloTabla;
    private JTable tabla;

    // ── UI Components ─────────────────────────────────────────────────────────
    private JLabel statusLabel;
    private JLabel seccionLabel;
    private JTextField searchField;
    private JPanel sidebarPanel;
    private JPanel buttonsPanel;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public CloudManagerGUI(String usuario, int usuarioId) {
        super("CloudManager");
        this.usuario = usuario;
        this.usuarioId = usuarioId;
        this.dao = new ElementoDAO();
        this.storageDir = resolverStorage();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        construir();
        recargar();
    }

    private Path resolverStorage() {
        Path dir = Path.of("storage").toAbsolutePath();
        try {
            Files.createDirectories(dir);
        } catch (IOException ignored) {
        }
        return dir;
    }

    private void construir() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_WHITE);
        add(sidebar(), BorderLayout.WEST);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BG_WHITE);
        mainPanel.add(topBar(), BorderLayout.NORTH);
        mainPanel.add(content(), BorderLayout.CENTER);
        mainPanel.add(statusBar(), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    // ── Sidebar (Dark Style like RegistroGUI Left Panel) ─────────────────────

    private JPanel sidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(Theme.ACCENT); // Negro/Gris muy oscuro
        sidebarPanel.setPreferredSize(new Dimension(200, 0));
        sidebarPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        renderSidebar();
        return sidebarPanel;
    }

    private void renderSidebar() {
        sidebarPanel.removeAll();

        // Logo / Title in Sidebar
        JLabel sideTitle = new JLabel("CloudManager");
        sideTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sideTitle.setForeground(Theme.TEXT_WHITE);
        sideTitle.setBorder(new EmptyBorder(32, 16, 32, 16));
        sideTitle.setAlignmentX(LEFT_ALIGNMENT);
        sidebarPanel.add(sideTitle);

        sidebarPanel.add(navItem("All files", seccionActual.equals("All files")));
        sidebarPanel.add(navItem("Favorites", seccionActual.equals("Favorites")));
        sidebarPanel.add(navItem("Recent", seccionActual.equals("Recent")));
        sidebarPanel.add(navItem("Trash", seccionActual.equals("Trash")));

        sidebarPanel.add(Box.createVerticalGlue());

        // Info usuario
        JLabel userLbl = new JLabel(usuario);
        userLbl.setFont(Theme.F_BOLD);
        userLbl.setForeground(Theme.TEXT_WHITE);
        userLbl.setBorder(new EmptyBorder(0, 16, 4, 16));
        userLbl.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnOut = linkButton("Sign out", new Color(180, 180, 180));
        btnOut.setFont(Theme.F_XS);
        btnOut.setBorder(new EmptyBorder(0, 16, 24, 16));
        btnOut.setAlignmentX(LEFT_ALIGNMENT);
        btnOut.addActionListener(e -> cerrarSesion());

        sidebarPanel.add(userLbl);
        sidebarPanel.add(btnOut);

        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private JPanel navItem(String name, boolean active) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        item.setOpaque(true);
        item.setBackground(active ? new Color(50, 50, 50) : Theme.ACCENT);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(name);
        lbl.setFont(active ? Theme.F_BOLD : Theme.F_BASE);
        lbl.setForeground(active ? Theme.TEXT_WHITE : new Color(160, 160, 160));
        item.add(lbl);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                seccionActual = name;
                seccionLabel.setText(name);
                renderSidebar();
                updateActionButtons();
                recargar();
            }

            public void mouseEntered(MouseEvent e) {
                if (!active)
                    item.setBackground(new Color(40, 40, 40));
            }

            public void mouseExited(MouseEvent e) {
                if (!active)
                    item.setBackground(Theme.ACCENT);
            }
        });
        return item;
    }

    // ── Top Bar (Search area) ────────────────────────────────────────────────

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_WHITE);
        bar.setBorder(new EmptyBorder(24, 24, 12, 24));

        searchField = new JTextField();
        searchField.setFont(Theme.F_BASE);
        searchField.setForeground(Theme.TEXT_MUTED);
        searchField.setText("Search files…");
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.setBackground(Theme.BG);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                new EmptyBorder(5, 12, 5, 12)));

        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search files…")) {
                    searchField.setText("");
                    searchField.setForeground(Theme.TEXT);
                    searchField.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(Theme.BORDER_FOCUS, 1),
                            new EmptyBorder(5, 12, 5, 12)));
                }
            }

            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search files…");
                    searchField.setForeground(Theme.TEXT_MUTED);
                }
                searchField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER, 1),
                        new EmptyBorder(5, 12, 5, 12)));
            }
        });
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                doSearch();
            }
        });

        bar.add(searchField, BorderLayout.WEST);
        return bar;
    }

    // ── Main Content Area ──────────────────────────────────────────────────

    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_WHITE);
        p.setBorder(new EmptyBorder(0, 24, 0, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_WHITE);
        header.setBorder(new EmptyBorder(12, 0, 24, 0));

        seccionLabel = new JLabel(seccionActual);
        seccionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        seccionLabel.setForeground(Theme.TEXT);

        buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(Theme.BG_WHITE);
        updateActionButtons();

        header.add(seccionLabel, BorderLayout.WEST);
        header.add(buttonsPanel, BorderLayout.EAST);

        p.add(header, BorderLayout.NORTH);
        p.add(buildTable(), BorderLayout.CENTER);
        return p;
    }

    private void updateActionButtons() {
        buttonsPanel.removeAll();
        if (seccionActual.equals("Trash")) {
            buttonsPanel.add(actionBtn("Restore", Theme.ACCENT, Theme.TEXT_WHITE, e -> doRestore()));
            buttonsPanel.add(
                    actionBtn("Delete permanently", Theme.BG_WHITE, Theme.ACCENT_DANGER, e -> doPermanentDelete()));
        } else {
            buttonsPanel.add(actionBtn("Upload", Theme.ACCENT, Theme.TEXT_WHITE, e -> doUpload()));
            buttonsPanel.add(secondaryBtn("New folder", e -> doNewFolder()));
            buttonsPanel.add(secondaryBtn("Favorite", e -> doToggleFavorite()));
            buttonsPanel.add(secondaryBtn("Rename", e -> doRename()));
            buttonsPanel.add(actionBtn("Move to Trash", Theme.BG_WHITE, Theme.ACCENT_DANGER, e -> doDelete()));
        }
        buttonsPanel.revalidate();
        buttonsPanel.repaint();
    }

    private JScrollPane buildTable() {
        String[] cols = { "ID", "ItemType", "Name", "Type", "Size", "Fav", "Modified" };
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setFont(Theme.F_BASE);
        tabla.setRowHeight(42);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Theme.BG); // Gris muy tenue
        tabla.setSelectionBackground(Theme.BG_HOVER);
        tabla.setSelectionForeground(Theme.TEXT);
        tabla.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader hdr = tabla.getTableHeader();
        hdr.setFont(Theme.F_BOLD);
        hdr.setBackground(Theme.BG_WHITE);
        hdr.setForeground(Theme.TEXT_MUTED);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        hdr.setPreferredSize(new Dimension(0, 40));

        hideCol(0);
        hideCol(1);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(350);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG_WHITE);
        return scroll;
    }

    private void hideCol(int col) {
        tabla.getColumnModel().getColumn(col).setMinWidth(0);
        tabla.getColumnModel().getColumn(col).setMaxWidth(0);
        tabla.getColumnModel().getColumn(col).setWidth(0);
    }

    private void recargar() {
        poblarTabla(dao.listarSeccion(usuarioId, seccionActual));
    }

    private void poblarTabla(List<Elemento> lista) {
        modeloTabla.setRowCount(0);
        for (Elemento e : lista) {
            String itemType = (e instanceof Carpeta) ? "FOLDER" : "FILE";
            modeloTabla.addRow(new Object[] {
                    e.getId(),
                    itemType,
                    e.getNombre(),
                    e.getTipo(),
                    e.getTamanoFormateado(),
                    e.isFavorito() ? "★" : "☆",
                    e.getFechaCreacion().format(FMT)
            });
        }
        status(lista.size() + " elements in " + seccionActual);
    }

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_WHITE);
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        statusLabel = new JLabel("System Ready");
        statusLabel.setFont(Theme.F_XS);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    // ── ACCIONES ─────────────────────────────────────────────────────────────

    private void doUpload() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
            return;
        File src = fc.getSelectedFile();
        String ext = "";
        int dot = src.getName().lastIndexOf('.');
        if (dot >= 0)
            ext = src.getName().substring(dot + 1).toLowerCase();

        Path dest = storageDir.resolve(src.getName());
        try {
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            warn("Copy failed: " + ex.getMessage());
            return;
        }

        dao.guardarArchivo(src.getName(), ext.isEmpty() ? "file" : ext, src.length(), usuarioId);
        recargar();
    }

    private void doNewFolder() {
        String name = JOptionPane.showInputDialog(this, "Folder name:");
        if (name == null || name.isBlank())
            return;
        dao.guardarCarpeta(name.strip(), usuarioId);
        recargar();
    }

    private void doToggleFavorite() {
        int row = tabla.getSelectedRow();
        if (row < 0)
            return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        boolean current = modeloTabla.getValueAt(row, 5).equals("★");

        if (type.equals("FOLDER"))
            dao.setEstadoCarpeta(id, "favorito", !current);
        else
            dao.setEstadoArchivo(id, "favorito", !current);
        recargar();
    }

    private void doRename() {
        int row = tabla.getSelectedRow();
        if (row < 0)
            return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        String current = (String) modeloTabla.getValueAt(row, 2);
        String newName = JOptionPane.showInputDialog(this, "New name:", current);
        if (newName == null || newName.isBlank())
            return;

        if (type.equals("FOLDER"))
            dao.renombrarCarpeta(id, newName.strip());
        else
            dao.renombrarArchivo(id, newName.strip());
        recargar();
    }

    private void doDelete() {
        int row = tabla.getSelectedRow();
        if (row < 0)
            return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);

        if (type.equals("FOLDER"))
            dao.setEstadoCarpeta(id, "eliminado", true);
        else
            dao.setEstadoArchivo(id, "eliminado", true);
        recargar();
    }

    private void doRestore() {
        int row = tabla.getSelectedRow();
        if (row < 0)
            return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);

        if (type.equals("FOLDER"))
            dao.setEstadoCarpeta(id, "eliminado", false);
        else
            dao.setEstadoArchivo(id, "eliminado", false);
        recargar();
    }

    private void doPermanentDelete() {
        int row = tabla.getSelectedRow();
        if (row < 0)
            return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        String name = (String) modeloTabla.getValueAt(row, 2);

        if (JOptionPane.showConfirmDialog(this, "Permanently delete this element?") != JOptionPane.YES_OPTION)
            return;

        if (type.equals("FOLDER"))
            dao.eliminarCarpetaFisica(id);
        else {
            dao.eliminarArchivoFisico(id);
            try {
                Files.deleteIfExists(storageDir.resolve(name));
            } catch (IOException ignored) {
            }
        }
        recargar();
    }

    private void doSearch() {
        String q = searchField.getText();
        if (q.equals("Search files…"))
            q = "";
        poblarTabla(dao.buscar(usuarioId, q));
    }

    private void cerrarSesion() {
        if (JOptionPane.showConfirmDialog(this, "Sign out?") == JOptionPane.YES_OPTION) {
            new RegistroGUI().setVisible(true);
            dispose();
        }
    }

    // ── Componentes de UI Estilizados ────────────────────────────────────────

    private JButton actionBtn(String text, Color bg, Color fg, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));

        if (bg.equals(Theme.BG_WHITE)) {
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER, 1),
                    new EmptyBorder(7, 15, 7, 15)));
        } else {
            b.setBorderPainted(false);
        }

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (bg.equals(Theme.BG_WHITE))
                    b.setBackground(Theme.BG_HOVER);
                else
                    b.setBackground(bg.brighter());
            }

            public void mouseExited(MouseEvent e) {
                b.setBackground(bg);
            }
        });
        b.addActionListener(al);
        return b;
    }

    private JButton secondaryBtn(String text, ActionListener al) {
        return actionBtn(text, Theme.BG_WHITE, Theme.TEXT, al);
    }

    private JButton linkButton(String text, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM);
        b.setForeground(fg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void status(String msg) {
        statusLabel.setText(msg);
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }
}