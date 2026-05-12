package com.cloudmanager.gui;

import com.cloudmanager.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Ventana de alerta con estilo personalizado de CloudManager.
 */
public class AlertDialog extends JDialog {

    // Indica si el usuario confirmó la acción en un diálogo de confirmación
    private boolean confirmed = false;

    // Constructor privado para configurar la ventana según el tipo de alerta (info, warning, error o confirmación)
    private AlertDialog(Window parent, String title, String message, Color accent, boolean confirmMode) {
        super(parent, title, Dialog.ModalityType.APPLICATION_MODAL);
        setUndecorated(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.bgWhite());
        wrapper.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 16, 0, 16));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.F_TITLE);
        titleLabel.setForeground(Theme.text());

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(8, 8));
        accentBar.setBorder(BorderFactory.createLineBorder(accent, 1));

        header.add(accentBar, BorderLayout.WEST);
        header.add(Box.createHorizontalStrut(12), BorderLayout.CENTER);
        header.add(titleLabel, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(12, 16, 0, 16));

        JLabel messageLabel = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        messageLabel.setFont(Theme.F_BASE);
        messageLabel.setForeground(Theme.text());
        content.add(messageLabel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Configurar los botones según el modo de confirmación o solo información, aplicando estilos coherentes con el tema
        if (confirmMode) {
            JButton noButton = new JButton("No");
            noButton.setFont(Theme.F_BOLD);
            noButton.setBackground(Theme.bgWhite());
            noButton.setForeground(Theme.text());
            noButton.setOpaque(true);
            noButton.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
            noButton.setFocusPainted(false);
            noButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            noButton.setPreferredSize(new Dimension(100, 36));
            noButton.addActionListener(e -> dispose());

            JButton yesButton = new JButton("Sí");
            yesButton.setFont(Theme.F_BOLD);
            yesButton.setBackground(Theme.accent());
            yesButton.setForeground(Theme.textOnAccent());
            yesButton.setOpaque(true);
            yesButton.setBorderPainted(false);
            yesButton.setFocusPainted(false);
            yesButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            yesButton.setPreferredSize(new Dimension(100, 36));
            yesButton.addActionListener(e -> {
                confirmed = true;
                dispose();
            });

            footer.add(noButton);
            footer.add(Box.createHorizontalStrut(10));
            footer.add(yesButton);
        } else {
            JButton accept = new JButton("Aceptar");
            accept.setFont(Theme.F_BOLD);
            accept.setBackground(Theme.accent());
            accept.setForeground(Theme.textOnAccent());
            accept.setOpaque(true);
            accept.setBorderPainted(false);
            accept.setFocusPainted(false);
            accept.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            accept.setPreferredSize(new Dimension(100, 36));
            accept.addActionListener(e -> dispose());
            footer.add(accept);
        }

        wrapper.add(header, BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);
        wrapper.add(footer, BorderLayout.SOUTH);

        getContentPane().add(wrapper);
        pack();
        setSize(Math.max(getWidth(), 360), getHeight());
        setLocationRelativeTo(parent);
    }

    // Método para mostrar un diálogo de advertencia con un mensaje específico
    public static void showWarning(Window parent, String message) {
        new AlertDialog(parent, "Aviso", message, Theme.accentDanger(), false).setVisible(true);
    }

    // Método para mostrar un diálogo de error con un mensaje específico
    public static void showError(Window parent, String message) {
        new AlertDialog(parent, "Error", message, Theme.accentDanger(), false).setVisible(true);
    }

    // Método para mostrar un diálogo de información con un mensaje específico
    public static void showInfo(Window parent, String message) {
        new AlertDialog(parent, "Información", message, Theme.accent(), false).setVisible(true);
    }

    // Método para mostrar un diálogo de confirmación con un mensaje específico y devolver si el usuario confirmó o no
    public static boolean showConfirm(Window parent, String message) {
        AlertDialog dialog = new AlertDialog(parent, "Confirmar", message, Theme.accent(), true);
        dialog.setVisible(true);
        return dialog.confirmed;
    }
}
