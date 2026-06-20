package com.comprog2.util;

import java.awt.Component;

import javax.swing.JOptionPane;

/**
 * Utility methods for showing reusable dialog messages.
 */
public final class DialogUtils {

    private DialogUtils() {
        // Utility class: prevent instantiation.
    }

    /**
     * Displays an error dialog with the provided message and title.
     *
     * @param parent  the parent component for dialog positioning
     * @param message the text to show in the error dialog
     * @param title   the dialog title
     */
    public static void showError(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Displays an informational dialog with the provided message and title.
     *
     * @param parent  the parent component for dialog positioning
     * @param message the text to show in the information dialog
     * @param title   the dialog title
     */
    public static void showInfo(Component parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a confirmation dialog with Yes/No options.
     *
     * @param parent  the parent component for dialog positioning
     * @param message the confirmation text to display
     * @param title   the dialog title
     * @return {@code true} if the user selects Yes, {@code false} otherwise
     */
    public static boolean confirmYesNo(Component parent, String message, String title) {
        int choice = JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }
}
