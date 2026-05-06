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
 * Implementa secciones: All files, Favorites, Recent, Trash.
 */
public class CloudManagerGUI extends JFrame {

    // ── Estado ────────────────────────────────────────────────────────────────
    private final String     usuario;
    private final int        usuarioId;
    private final ElementoDAO dao;
    private final Path       storageDir;
    private String           seccionActual = "All files";

    // ── Tabla ─────────────────────────────────────────────────────────────────
    private DefaultTableModel modeloTabla;
    private JTable            tabla;

    // ── UI Components ─────────────────────────────────────────────────────────
    private JLabel     statusLabel;
    private JLabel     seccionLabel;
    private JTextField searchField;
    private JPanel     sidebarPanel;
    private JPanel     buttonsPanel;

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public CloudManagerGUI(String usuario, int usuarioId) {
        super("CloudManager  —  " + usuario);
        this.usuario   = usuario;
        this.usuarioId = usuarioId;
        this.dao       = new ElementoDAO();
        this.storageDir = resolverStorage();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        construir();
        recargar();
    }

    private Path resolverStorage() {
        Path dir = Path.of("storage").toAbsolutePath();
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        return dir;
    }

    private void construir() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_WHITE);
        add(topBar(),    BorderLayout.NORTH);
        add(sidebar(),   BorderLayout.WEST);
        add(content(),   BorderLayout.CENTER);
        add(statusBar(), BorderLayout.SOUTH);
    }

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JLabel logo = new JLabel("   CloudManager");
        logo.setFont(Theme.F_LG);
        logo.setForeground(Theme.TEXT);
        logo.setBorder(new EmptyBorder(12, 8, 12, 0));

        searchField = new JTextField();
        searchField.setFont(Theme.F_BASE);
        searchField.setForeground(Theme.TEXT_MUTED);
        searchField.setText("Search…");
        searchField.setPreferredSize(new Dimension(240, 32));
        searchField.setBackground(Theme.BG);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(5, 10, 5, 10)));
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search…")) {
                    searchField.setText(""); searchField.setForeground(Theme.TEXT);
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search…"); searchField.setForeground(Theme.TEXT_MUTED);
                }
            }
        });
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { doSearch(); }
        });

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        center.setBackground(Theme.BG_WHITE);
        center.add(searchField);

        JLabel userLbl = new JLabel(usuario + "   ");
        userLbl.setFont(Theme.F_SM);
        userLbl.setForeground(Theme.TEXT_MUTED);

        JButton btnOut = linkButton("Sign out", Theme.ACCENT_DANGER);
        btnOut.addActionListener(e -> cerrarSesion());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(Theme.BG_WHITE);
        right.setBorder(new EmptyBorder(0, 0, 0, 16));
        right.add(userLbl);
        right.add(btnOut);

        bar.add(logo,   BorderLayout.WEST);
        bar.add(center, BorderLayout.CENTER);
        bar.add(right,  BorderLayout.EAST);
        return bar;
    }

    private JPanel sidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(Theme.BG_WHITE);
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));
        sidebarPanel.setPreferredSize(new Dimension(180, 0));

        renderSidebar();
        return sidebarPanel;
    }

    private void renderSidebar() {
        sidebarPanel.removeAll();
        sidebarPanel.add(Box.createVerticalStrut(20));
        sidebarPanel.add(navItem("All files", seccionActual.equals("All files")));
        sidebarPanel.add(navItem("Favorites", seccionActual.equals("Favorites")));
        sidebarPanel.add(navItem("Recent",    seccionActual.equals("Recent")));
        sidebarPanel.add(navItem("Trash",     seccionActual.equals("Trash")));
        sidebarPanel.add(Box.createVerticalGlue());

        JLabel storeLbl = new JLabel("  " + storageDir.getFileName());
        storeLbl.setFont(Theme.F_XS);
        storeLbl.setForeground(Theme.TEXT_MUTED);
        sidebarPanel.add(storeLbl);
        sidebarPanel.add(Box.createVerticalStrut(12));
        
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private JPanel navItem(String name, boolean active) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        item.setBackground(active ? Theme.BG_HOVER : Theme.BG_WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel lbl = new JLabel(name);
        lbl.setFont(active ? Theme.F_BOLD : Theme.F_BASE);
        lbl.setForeground(active ? Theme.TEXT : Theme.TEXT_MUTED);
        item.add(lbl);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                seccionActual = name;
                seccionLabel.setText(name);
                renderSidebar();
                updateActionButtons();
                recargar();
            }
            public void mouseEntered(MouseEvent e) { if (!active) item.setBackground(Theme.BG_HOVER); }
            public void mouseExited(MouseEvent e)  { if (!active) item.setBackground(Theme.BG_WHITE); }
        });
        return item;
    }

    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_WHITE);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setBackground(Theme.BG_WHITE);
        actionBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(10, 16, 10, 16)));

        seccionLabel = new JLabel(seccionActual);
        seccionLabel.setFont(Theme.F_BOLD);
        seccionLabel.setForeground(Theme.TEXT);

        buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttonsPanel.setBackground(Theme.BG_WHITE);
        updateActionButtons();

        actionBar.add(seccionLabel, BorderLayout.WEST);
        actionBar.add(buttonsPanel, BorderLayout.EAST);

        p.add(actionBar,    BorderLayout.NORTH);
        p.add(buildTable(), BorderLayout.CENTER);
        return p;
    }

    private void updateActionButtons() {
        buttonsPanel.removeAll();
        if (seccionActual.equals("Trash")) {
            buttonsPanel.add(actionBtn("Restore", Theme.ACCENT, Theme.TEXT_WHITE, e -> doRestore()));
            buttonsPanel.add(actionBtn("Permanent Delete", Theme.BG_WHITE, Theme.ACCENT_DANGER, e -> doPermanentDelete()));
        } else {
            buttonsPanel.add(actionBtn("Upload", Theme.ACCENT, Theme.TEXT_WHITE, e -> doUpload()));
            buttonsPanel.add(actionBtn("New folder", Theme.BG_WHITE, Theme.TEXT, e -> doNewFolder()));
            buttonsPanel.add(actionBtn("Favorite", Theme.BG_WHITE, Theme.TEXT, e -> doToggleFavorite()));
            buttonsPanel.add(actionBtn("Rename", Theme.BG_WHITE, Theme.TEXT, e -> doRename()));
            buttonsPanel.add(actionBtn("Delete", Theme.BG_WHITE, Theme.ACCENT_DANGER, e -> doDelete()));
        }
        buttonsPanel.revalidate();
        buttonsPanel.repaint();
    }

    private JScrollPane buildTable() {
        String[] cols = {"ID", "ItemType", "Name", "Type", "Size", "Fav", "Date"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modeloTabla);
        tabla.setFont(Theme.F_BASE);
        tabla.setRowHeight(35);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Theme.BORDER);
        tabla.setSelectionBackground(Theme.BG_HOVER);
        tabla.setSelectionForeground(Theme.TEXT);

        JTableHeader hdr = tabla.getTableHeader();
        hdr.setFont(Theme.F_BOLD);
        hdr.setBackground(Theme.BG);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        hideCol(0); hideCol(1);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(300);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(50);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(140);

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
            modeloTabla.addRow(new Object[]{
                e.getId(),
                itemType,
                e.getNombre(),
                e.getTipo(),
                e.getTamanoFormateado(),
                e.isFavorito() ? "★" : "☆",
                e.getFechaCreacion().format(FMT)
            });
        }
        status(seccionActual + ": " + lista.size() + " items");
    }

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            new EmptyBorder(4, 16, 4, 16)));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(Theme.F_XS);
        statusLabel.setForeground(Theme.TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    // ── ACCIONES ─────────────────────────────────────────────────────────────

    private void doUpload() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File src = fc.getSelectedFile();
        String ext = "";
        int dot = src.getName().lastIndexOf('.');
        if (dot >= 0) ext = src.getName().substring(dot + 1).toLowerCase();

        Path dest = storageDir.resolve(src.getName());
        try { Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING); }
        catch (IOException ex) { warn("Copy failed: " + ex.getMessage()); return; }

        dao.guardarArchivo(src.getName(), ext.isEmpty() ? "file" : ext, src.length(), usuarioId);
        recargar();
    }

    private void doNewFolder() {
        String name = JOptionPane.showInputDialog(this, "Folder name:");
        if (name == null || name.isBlank()) return;
        dao.guardarCarpeta(name.strip(), usuarioId);
        recargar();
    }

    private void doToggleFavorite() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        boolean current = modeloTabla.getValueAt(row, 5).equals("★");
        
        if (type.equals("FOLDER")) dao.setEstadoCarpeta(id, "favorito", !current);
        else dao.setEstadoArchivo(id, "favorito", !current);
        recargar();
    }

    private void doRename() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        String current = (String) modeloTabla.getValueAt(row, 2);
        String newName = JOptionPane.showInputDialog(this, "New name:", current);
        if (newName == null || newName.isBlank()) return;
        
        if (type.equals("FOLDER")) dao.renombrarCarpeta(id, newName.strip());
        else dao.renombrarArchivo(id, newName.strip());
        recargar();
    }

    private void doDelete() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        
        if (type.equals("FOLDER")) dao.setEstadoCarpeta(id, "eliminado", true);
        else dao.setEstadoArchivo(id, "eliminado", true);
        recargar();
        status("Moved to Trash");
    }

    private void doRestore() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        
        if (type.equals("FOLDER")) dao.setEstadoCarpeta(id, "eliminado", false);
        else dao.setEstadoArchivo(id, "eliminado", false);
        recargar();
        status("Restored item");
    }

    private void doPermanentDelete() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        String name = (String) modeloTabla.getValueAt(row, 2);

        if (JOptionPane.showConfirmDialog(this, "Delete permanently?") != JOptionPane.YES_OPTION) return;

        if (type.equals("FOLDER")) dao.eliminarCarpetaFisica(id);
        else {
            dao.eliminarArchivoFisico(id); 
            try { Files.deleteIfExists(storageDir.resolve(name)); } catch (IOException ignored) {}
        }
        recargar();
    }

    private void doSearch() {
        String q = searchField.getText();
        if (q.equals("Search…")) q = "";
        poblarTabla(dao.buscar(usuarioId, q));
    }

    private void cerrarSesion() {
        if (JOptionPane.showConfirmDialog(this, "Sign out?") == JOptionPane.YES_OPTION) {
            new RegistroGUI().setVisible(true); dispose();
        }
    }

    private JButton actionBtn(String text, Color bg, Color fg, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM); b.setBackground(bg); b.setForeground(fg);
        b.setOpaque(true); b.setFocusPainted(false); b.setBorderPainted(bg.equals(Theme.BG_WHITE));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(al);
        return b;
    }

    private JButton linkButton(String text, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM); b.setForeground(fg);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void status(String msg) { statusLabel.setText(msg); }
    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg); }
}