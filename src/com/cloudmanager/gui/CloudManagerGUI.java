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
    private JPanel     centerCard;

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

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

    private Path resolverStorage() {
        Path dir = Path.of("storage").toAbsolutePath();
        try { Files.createDirectories(dir); } catch (IOException ignored) {}
        return dir;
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
        
        // Si estamos en settings, mostramos settings, si no, la tabla
        if (seccionActual.equals("Settings")) showSettings();
        else centerCard.add(content(), BorderLayout.CENTER);
        
        mainPanel.add(centerCard, BorderLayout.CENTER);
        mainPanel.add(statusBar(), BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
        
        revalidate();
        repaint();
    }

    // ── Sidebar ──────────────────────────────────────────────────────────────

    private JPanel sidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(Theme.sidebarBg()); 
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        renderSidebar();
        return sidebarPanel;
    }

    private void renderSidebar() {
        sidebarPanel.removeAll();
        
        JLabel sideTitle = new JLabel("CloudManager");
        sideTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        sideTitle.setForeground(Theme.textWhite());
        sideTitle.setBorder(new EmptyBorder(32, 16, 32, 16));
        sideTitle.setAlignmentX(LEFT_ALIGNMENT);
        sidebarPanel.add(sideTitle);

        sidebarPanel.add(navItem("All files", seccionActual.equals("All files")));
        sidebarPanel.add(navItem("Favorites", seccionActual.equals("Favorites")));
        sidebarPanel.add(navItem("Recent",    seccionActual.equals("Recent")));
        sidebarPanel.add(navItem("Trash",     seccionActual.equals("Trash")));
        
        sidebarPanel.add(Box.createVerticalStrut(20));
        sidebarPanel.add(navItem("Settings",  seccionActual.equals("Settings")));
        
        sidebarPanel.add(Box.createVerticalGlue());

        JLabel userLbl = new JLabel(usuario);
        userLbl.setFont(Theme.F_BOLD);
        userLbl.setForeground(Theme.textWhite());
        userLbl.setBorder(new EmptyBorder(0, 16, 4, 16));
        userLbl.setAlignmentX(LEFT_ALIGNMENT);
        
        JButton btnOut = linkButton("Sign out", new Color(180, 180, 180));
        btnOut.setFont(Theme.F_XS);
        btnOut.setBorder(new EmptyBorder(0, 16, 24, 16));
        btnOut.setAlignmentX(LEFT_ALIGNMENT);
        btnOut.addActionListener(e -> cerrarSesion());

        sidebarPanel.add(userLbl);
        sidebarPanel.add(btnOut);
    }

    private JPanel navItem(String name, boolean active) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        item.setOpaque(true);
        Color activeBg = Theme.darkMode ? new Color(40, 40, 40) : new Color(50, 50, 50);
        item.setBackground(active ? activeBg : Theme.sidebarBg());
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel lbl = new JLabel(name);
        lbl.setFont(active ? Theme.F_BOLD : Theme.F_BASE);
        lbl.setForeground(Theme.textWhite());
        if (!active) lbl.setForeground(new Color(160, 160, 160));
        item.add(lbl);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                seccionActual = name;
                construir();
                if (!name.equals("Settings")) recargar();
            }
            public void mouseEntered(MouseEvent e) { 
                if (!active) item.setBackground(Theme.darkMode ? new Color(50, 50, 50) : new Color(40, 40, 40)); 
            }
            public void mouseExited(MouseEvent e)  { if (!active) item.setBackground(Theme.sidebarBg()); }
        });
        return item;
    }

    // ── Top Bar ──────────────────────────────────────────────────────────────

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.bgWhite());
        bar.setBorder(new EmptyBorder(24, 24, 12, 24));

        searchField = new JTextField();
        searchField.setFont(Theme.F_BASE);
        searchField.setForeground(Theme.textMuted());
        searchField.setText("Search files…");
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.setBackground(Theme.bg());
        searchField.setCaretColor(Theme.text());
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.border(), 1),
            new EmptyBorder(5, 12, 5, 12)));
        
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search files…")) {
                    searchField.setText(""); searchField.setForeground(Theme.text());
                }
                searchField.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.borderFocus(), 1),
                    new EmptyBorder(5, 12, 5, 12)));
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search files…"); searchField.setForeground(Theme.textMuted());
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

    // ── Content Area (Table) ────────────────────────────────────────────────

    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.bgWhite());
        p.setBorder(new EmptyBorder(0, 24, 0, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.bgWhite());
        header.setBorder(new EmptyBorder(12, 0, 24, 0));

        seccionLabel = new JLabel(seccionActual);
        seccionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        seccionLabel.setForeground(Theme.text());

        buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(Theme.bgWhite());
        updateActionButtons();

        header.add(seccionLabel, BorderLayout.WEST);
        header.add(buttonsPanel, BorderLayout.EAST);

        p.add(header, BorderLayout.NORTH);
        p.add(buildTable(), BorderLayout.CENTER);
        return p;
    }

    // ── Settings View ────────────────────────────────────────────────────────

    private void showSettings() {
        centerCard.removeAll();
        
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Theme.bgWhite());
        p.setBorder(new EmptyBorder(12, 24, 24, 24));

        JLabel title = new JLabel("Configuration");
        title.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        title.setForeground(Theme.text());
        title.setAlignmentX(LEFT_ALIGNMENT);
        
        p.add(title);
        p.add(Box.createVerticalStrut(32));

        p.add(settingRow("Dark Mode", "Toggle between light and dark theme", () -> {
            Theme.darkMode = !Theme.darkMode;
            Theme.save(); // PERSISTENCIA
            construir();  // RECARGA TOTAL
        }));

        centerCard.add(p, BorderLayout.CENTER);
    }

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
        
        JLabel t = new JLabel(title);
        t.setFont(Theme.F_MD);
        t.setForeground(Theme.text());
        
        JLabel d = new JLabel(desc);
        d.setFont(Theme.F_SM);
        d.setForeground(Theme.textMuted());
        
        left.add(t);
        left.add(d);

        JButton btn = actionBtn(Theme.darkMode ? "Disable" : "Enable", 
                               Theme.accent(), Theme.textWhite(), e -> onToggle.run());
        
        row.add(left, BorderLayout.WEST);
        row.add(btn, BorderLayout.EAST);
        return row;
    }

    // ── Acciones de Tabla ────────────────────────────────────────────────────

    private void updateActionButtons() {
        if (buttonsPanel == null) return;
        buttonsPanel.removeAll();
        if (seccionActual.equals("Trash")) {
            buttonsPanel.add(actionBtn("Restore", Theme.accent(), Theme.textWhite(), e -> doRestore()));
            buttonsPanel.add(actionBtn("Delete permanently", Theme.bgWhite(), Theme.accentDanger(), e -> doPermanentDelete()));
        } else if (!seccionActual.equals("Settings")) {
            buttonsPanel.add(actionBtn("Upload", Theme.accent(), Theme.textWhite(), e -> doUpload()));
            buttonsPanel.add(secondaryBtn("New folder", e -> doNewFolder()));
            buttonsPanel.add(secondaryBtn("Favorite", e -> doToggleFavorite()));
            buttonsPanel.add(secondaryBtn("Rename", e -> doRename()));
            buttonsPanel.add(actionBtn("Move to Trash", Theme.bgWhite(), Theme.accentDanger(), e -> doDelete()));
        }
    }

    private JScrollPane buildTable() {
        String[] cols = {"ID", "ItemType", "Name", "Type", "Size", "Fav", "Modified"};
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

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.bgWhite());
        return scroll;
    }

    private void hideCol(int col) {
        tabla.getColumnModel().getColumn(col).setMinWidth(0);
        tabla.getColumnModel().getColumn(col).setMaxWidth(0);
        tabla.getColumnModel().getColumn(col).setWidth(0);
    }

    private void recargar() {
        if (seccionActual.equals("Settings")) return;
        poblarTabla(dao.listarSeccion(usuarioId, seccionActual));
    }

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
                e.isFavorito() ? "★" : "☆",
                e.getFechaCreacion().format(FMT)
            });
        }
        status(lista.size() + " elements in " + seccionActual);
    }

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.bgWhite());
        bar.setBorder(new EmptyBorder(16, 24, 16, 24));
        statusLabel = new JLabel("System Ready");
        statusLabel.setFont(Theme.F_XS);
        statusLabel.setForeground(Theme.textMuted());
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
    }

    private void doRestore() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        
        if (type.equals("FOLDER")) dao.setEstadoCarpeta(id, "eliminado", false);
        else dao.setEstadoArchivo(id, "eliminado", false);
        recargar();
    }

    private void doPermanentDelete() {
        int row = tabla.getSelectedRow();
        if (row < 0) return;
        int id = (int) modeloTabla.getValueAt(row, 0);
        String type = (String) modeloTabla.getValueAt(row, 1);
        String name = (String) modeloTabla.getValueAt(row, 2);

        if (JOptionPane.showConfirmDialog(this, "Permanently delete this element?") != JOptionPane.YES_OPTION) return;

        if (type.equals("FOLDER")) dao.eliminarCarpetaFisica(id);
        else {
            dao.eliminarArchivoFisico(id);
            try { Files.deleteIfExists(storageDir.resolve(name)); } catch (IOException ignored) {}
        }
        recargar();
    }

    private void doSearch() {
        String q = searchField.getText();
        if (q.equals("Search files…")) q = "";
        poblarTabla(dao.buscar(usuarioId, q));
    }

    private void cerrarSesion() {
        if (JOptionPane.showConfirmDialog(this, "Sign out?") == JOptionPane.YES_OPTION) {
            new RegistroGUI().setVisible(true); dispose();
        }
    }

    // ── Componentes de UI Estilizados ────────────────────────────────────────

    private JButton actionBtn(String text, Color bg, Color fg, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM);
        b.setBackground(bg);
        b.setForeground(fg);
        if (bg.equals(Theme.accent())) b.setForeground(Theme.textOnAccent());
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        
        if (bg.equals(Theme.bgWhite())) {
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border(), 1),
                new EmptyBorder(7, 15, 7, 15)));
        } else {
            b.setBorderPainted(false);
        }

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (bg.equals(Theme.bgWhite())) b.setBackground(Theme.bgHover());
                else if (Theme.darkMode && bg.equals(Theme.accent())) b.setBackground(new Color(220, 220, 220));
                else b.setBackground(bg.brighter());
            }
            public void mouseExited(MouseEvent e) { b.setBackground(bg); }
        });
        b.addActionListener(al);
        return b;
    }

    private JButton secondaryBtn(String text, ActionListener al) {
        return actionBtn(text, Theme.bgWhite(), Theme.text(), al);
    }

    private JButton linkButton(String text, Color fg) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM); b.setForeground(fg);
        b.setOpaque(false); b.setContentAreaFilled(false); b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void status(String msg) { if (statusLabel != null) statusLabel.setText(msg); }
    private void warn(String msg) { JOptionPane.showMessageDialog(this, msg); }
}