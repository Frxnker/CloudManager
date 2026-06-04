package com.cloudmanager.gui;

import com.cloudmanager.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Ventana de alerta con estilo personalizado de CloudManager.
 */
public class AlertDialog extends JDialog {

    private boolean confirmed = false;
    private String inputValue = null;
    private JTextField inputField;

    private AlertDialog(Window parent, String title, String message, Color accent, boolean confirmMode, boolean inputMode, String initialInput) {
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

        header.add(accentBar, BorderLayout.WEST);
        header.add(Box.createHorizontalStrut(12), BorderLayout.CENTER);
        header.add(titleLabel, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(12, 16, 0, 16));

        JLabel messageLabel = new JLabel("<html>" + message.replace("\n", "<br>") + "</html>");
        messageLabel.setFont(Theme.F_BASE);
        messageLabel.setForeground(Theme.text());
        content.add(messageLabel, BorderLayout.NORTH);

         // Si es un diálogo de entrada, agregar el campo de texto
        if (inputMode) {
            inputField = new JTextField(initialInput);
            inputField.setFont(Theme.F_MD);
            inputField.setBackground(Theme.bg());
            inputField.setForeground(Theme.text());
            inputField.setCaretColor(Theme.text());
            inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border(), 1),
                new EmptyBorder(8, 12, 8, 12)
            ));
            
            JPanel inputWrapper = new JPanel(new BorderLayout());
            inputWrapper.setOpaque(false);
            inputWrapper.setBorder(new EmptyBorder(12, 0, 0, 0));
            inputWrapper.add(inputField, BorderLayout.CENTER);
            content.add(inputWrapper, BorderLayout.CENTER);

            inputField.addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        inputValue = inputField.getText();
                        dispose();
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        inputValue = null;
                        dispose();
                    }
                }
            });
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Si es modo confirmación o entrada, mostrar botones "Sí/No" o "Aceptar/Cancelar". Si no, solo "Aceptar".
        if (confirmMode || inputMode) {
            JButton noButton = new JButton("Cancelar");
            noButton.setFont(Theme.F_BOLD);
            noButton.setBackground(Theme.bgWhite());
            noButton.setForeground(Theme.text());
            noButton.setOpaque(true);
            noButton.setBorder(BorderFactory.createLineBorder(Theme.border(), 1));
            noButton.setFocusPainted(false);
            noButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            noButton.setPreferredSize(new Dimension(100, 36));
            noButton.addActionListener(e -> {
                inputValue = null;
                dispose();
            });

            JButton yesButton = new JButton(inputMode ? "Aceptar" : "Sí");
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
                // Si es un diálogo de entrada, guardar el valor antes de cerrar
                if (inputMode) inputValue = inputField.getText();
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
        setSize(Math.max(getWidth(), 380), getHeight());
        setLocationRelativeTo(parent);
    }

    // Métodos estáticos de conveniencia para mostrar diferentes tipos de diálogos
    public static void showWarning(Window parent, String message) {
        new AlertDialog(parent, "Aviso", message, Theme.accentDanger(), false, false, null).setVisible(true);
    }

    // Para errores críticos que requieren atención inmediata
    public static void showError(Window parent, String message) {
        new AlertDialog(parent, "Error", message, Theme.accentDanger(), false, false, null).setVisible(true);
    }

    // Para mensajes informativos sin opciones, solo un botón "Aceptar"
    public static void showInfo(Window parent, String message) {
        new AlertDialog(parent, "Información", message, Theme.accent(), false, false, null).setVisible(true);
    }

    // Devuelve true si el usuario confirmó, false si canceló
    public static boolean showConfirm(Window parent, String message) {
        AlertDialog dialog = new AlertDialog(parent, "Confirmar", message, Theme.accent(), true, false, null);
        dialog.setVisible(true);
        return dialog.confirmed;
    }

    // Devuelve el texto ingresado si el usuario aceptó, o null si canceló
    public static String showInput(Window parent, String title, String message, String initial) {
        AlertDialog dialog = new AlertDialog(parent, title, message, Theme.accent(), false, true, initial);
        dialog.setVisible(true);
        return dialog.inputValue;
    }
}
