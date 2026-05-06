package com.cloudmanager.gui;

import com.cloudmanager.ui.Theme;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Ventana principal del gestor.
 * Diseño: sidebar izquierdo + área de contenido. Sin adornos.
 */
public class CloudManagerGUI extends JFrame {

    private final String usuario;
    private DefaultTableModel modelo;
    private JTable tabla;
    private JLabel statusLabel;
    private JTextField searchField;

    public CloudManagerGUI(String usuario) {
        super("CloudManager  —  " + usuario);
        this.usuario = usuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 620);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(null);
        construir();
    }

    // ── Construcción ──────────────────────────────────────────────────────────

    private void construir() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG);
        add(topBar(),  BorderLayout.NORTH);
        add(sidebar(), BorderLayout.WEST);
        add(content(), BorderLayout.CENTER);
        add(statusBar(), BorderLayout.SOUTH);
        cargarEjemplos();
    }

    // ── Barra Superior ────────────────────────────────────────────────────────

    private JPanel topBar() {
        JPanel bar = new JPanel(new BorderLayout(0, 0));
        bar.setBackground(Theme.BG_WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        // Logo
        JLabel logo = new JLabel("   CloudManager");
        logo.setFont(Theme.F_LG);
        logo.setForeground(Theme.TEXT);
        logo.setBorder(new EmptyBorder(12, 8, 12, 0));

        // Buscador
        searchField = new JTextField();
        searchField.setFont(Theme.F_BASE);
        searchField.setForeground(Theme.TEXT_MUTED);
        searchField.setText("Search files...");
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        searchField.setBackground(Theme.BG);
        searchField.setMaximumSize(new Dimension(280, 32));
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search files...")) {
                    searchField.setText("");
                    searchField.setForeground(Theme.TEXT);
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search files...");
                    searchField.setForeground(Theme.TEXT_MUTED);
                }
            }
        });
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { filtrar(); }
        });

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        center.setBackground(Theme.BG_WHITE);
        center.add(searchField);
        searchField.setPreferredSize(new Dimension(260, 32));

        // Usuario + salir
        JLabel userLabel = new JLabel(usuario + "   ");
        userLabel.setFont(Theme.F_SM);
        userLabel.setForeground(Theme.TEXT_MUTED);

        JButton btnSalir = linkButton("Sign out", Theme.ACCENT_DANGER);
        btnSalir.addActionListener(e -> cerrarSesion());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setBackground(Theme.BG_WHITE);
        right.setBorder(new EmptyBorder(0, 0, 0, 16));
        right.add(userLabel);
        right.add(btnSalir);

        bar.add(logo,   BorderLayout.WEST);
        bar.add(center, BorderLayout.CENTER);
        bar.add(right,  BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────

    private JPanel sidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.BG_WHITE);
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));
        side.setPreferredSize(new Dimension(160, 0));

        side.add(Box.createVerticalStrut(20));
        side.add(navItem("All files",  true));
        side.add(navItem("Favorites", false));
        side.add(navItem("Recent",    false));
        side.add(navItem("Trash",     false));

        side.add(Box.createVerticalGlue());

        JLabel storage = new JLabel("  3.4 GB / 15 GB");
        storage.setFont(Theme.F_XS);
        storage.setForeground(Theme.TEXT_MUTED);
        storage.setAlignmentX(LEFT_ALIGNMENT);
        side.add(storage);
        side.add(Box.createVerticalStrut(16));

        return side;
    }

    private JPanel navItem(String name, boolean active) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        item.setBackground(active ? Theme.BG_HOVER : Theme.BG_WHITE);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(name);
        lbl.setFont(active ? Theme.F_BOLD : Theme.F_BASE);
        lbl.setForeground(active ? Theme.TEXT : Theme.TEXT_MUTED);
        item.add(lbl);

        item.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { item.setBackground(Theme.BG_HOVER); }
            public void mouseExited(MouseEvent e)  { item.setBackground(active ? Theme.BG_HOVER : Theme.BG_WHITE); }
        });
        return item;
    }

    // ── Área Central ──────────────────────────────────────────────────────────

    private JPanel content() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(Theme.BG_WHITE);

        // Barra de acciones
        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setBackground(Theme.BG_WHITE);
        actionBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
            new EmptyBorder(10, 16, 10, 16)
        ));

        JLabel path = new JLabel("All files");
        path.setFont(Theme.F_BOLD);
        path.setForeground(Theme.TEXT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setBackground(Theme.BG_WHITE);
        buttons.add(actionButton("Upload",      Theme.ACCENT,        Theme.TEXT_WHITE, e -> doUpload()));
        buttons.add(actionButton("New folder",  Theme.BG_WHITE,      Theme.TEXT,       e -> doNewFolder()));
        buttons.add(actionButton("Rename",      Theme.BG_WHITE,      Theme.TEXT,       e -> doRename()));
        buttons.add(actionButton("Delete",      Theme.BG_WHITE,      Theme.ACCENT_DANGER, e -> doDelete()));

        actionBar.add(path,    BorderLayout.WEST);
        actionBar.add(buttons, BorderLayout.EAST);

        p.add(actionBar,    BorderLayout.NORTH);
        p.add(buildTable(), BorderLayout.CENTER);
        return p;
    }

    private JScrollPane buildTable() {
        String[] cols = {"Name", "Type", "Size", "Owner", "Date"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modelo);
        tabla.setFont(Theme.F_BASE);
        tabla.setForeground(Theme.TEXT);
        tabla.setBackground(Theme.BG_WHITE);
        tabla.setRowHeight(32);
        tabla.setShowGrid(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(Theme.BORDER);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(Theme.BG_HOVER);
        tabla.setSelectionForeground(Theme.TEXT);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(Theme.F_BOLD);
        header.setBackground(Theme.BG);
        header.setForeground(Theme.TEXT_MUTED);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        header.setReorderingAllowed(false);

        // Anchos
        tabla.getColumnModel().getColumn(0).setPreferredWidth(300);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BG_WHITE);
        return scroll;
    }

    // ── Status Bar ────────────────────────────────────────────────────────────

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            new EmptyBorder(4, 16, 4, 16)
        ));
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(Theme.F_XS);
        statusLabel.setForeground(Theme.TEXT_MUTED);

        JLabel version = new JLabel("CloudManager 1.0");
        version.setFont(Theme.F_XS);
        version.setForeground(Theme.TEXT_MUTED);

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(version,     BorderLayout.EAST);
        return bar;
    }

    // ── Datos de ejemplo ─────────────────────────────────────────────────────

    private void cargarEjemplos() {
        Object[][] rows = {
            {"Documents",        "Folder", "—",       usuario,      "2026-04-01"},
            {"Images",           "Folder", "—",       usuario,      "2026-04-01"},
            {"Proyecto_Final.pdf","PDF",   "2.4 MB",  usuario,      "2026-04-20"},
            {"Apuntes.docx",     "Word",   "512 KB",  usuario,      "2026-04-22"},
            {"Notas.xlsx",       "Excel",  "128 KB",  usuario,      "2026-04-23"},
            {"Shared drive",     "Link",   "—",       "Shared",     "2026-03-10"},
            {"foto_viaje.jpg",   "Image",  "3.1 MB",  usuario,      "2026-04-15"},
        };
        for (Object[] row : rows) modelo.addRow(row);
        status(modelo.getRowCount() + " items");
    }

    // ── Acciones CRUD ─────────────────────────────────────────────────────────

    private void doUpload() {
        JFileChooser fc = new JFileChooser();
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            var f = fc.getSelectedFile();
            String ext = f.getName().contains(".") ? f.getName().substring(f.getName().lastIndexOf('.') + 1).toUpperCase() : "File";
            modelo.addRow(new Object[]{f.getName(), ext, fmtBytes(f.length()), usuario, java.time.LocalDate.now().toString()});
            status("Uploaded: " + f.getName());
        }
    }

    private void doNewFolder() {
        String name = JOptionPane.showInputDialog(this, "Folder name:", "New folder", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.isBlank()) {
            modelo.addRow(new Object[]{name.strip(), "Folder", "—", usuario, java.time.LocalDate.now().toString()});
            status("Created: " + name.strip());
        }
    }

    private void doRename() {
        int row = tabla.getSelectedRow();
        if (row < 0) { warn("Select a file first."); return; }
        String cur = modelo.getValueAt(row, 0).toString();
        String nw  = JOptionPane.showInputDialog(this, "New name:", cur);
        if (nw != null && !nw.isBlank()) {
            modelo.setValueAt(nw.strip(), row, 0);
            status("Renamed to: " + nw.strip());
        }
    }

    private void doDelete() {
        int row = tabla.getSelectedRow();
        if (row < 0) { warn("Select a file first."); return; }
        String name = modelo.getValueAt(row, 0).toString();
        int ok = JOptionPane.showConfirmDialog(this, "Delete \"" + name + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            modelo.removeRow(row);
            status("Deleted: " + name);
        }
    }

    private void filtrar() {
        String q = searchField.getText().toLowerCase().strip();
        TableRowSorter<DefaultTableModel> s = new TableRowSorter<>(modelo);
        tabla.setRowSorter(s);
        s.setRowFilter(q.isEmpty() || q.equals("search files...") ? null : RowFilter.regexFilter("(?i)" + q, 0, 1));
    }

    private void cerrarSesion() {
        int ok = JOptionPane.showConfirmDialog(this, "Sign out?", "Sign out", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            new RegistroGUI().setVisible(true);
            dispose();
        }
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────

    private JButton actionButton(String text, Color bg, Color fg, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_SM);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setFocusPainted(false);
        if (bg.equals(Theme.BG_WHITE)) {
            b.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        } else {
            b.setBorderPainted(false);
        }
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.equals(Theme.BG_WHITE) ? Theme.BG_HOVER : bg.darker()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        b.addActionListener(al);
        return b;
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

    private void status(String msg) { statusLabel.setText(msg); }
    private void warn(String msg)   { JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.INFORMATION_MESSAGE); }

    private String fmtBytes(long b) {
        if (b < 1024)       return b + " B";
        if (b < 1024*1024)  return String.format("%.0f KB", b / 1024.0);
        return String.format("%.1f MB", b / (1024.0 * 1024));
    }
}