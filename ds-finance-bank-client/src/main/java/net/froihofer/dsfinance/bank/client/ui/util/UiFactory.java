package net.froihofer.dsfinance.bank.client.ui.util;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Stateless Swing building blocks shared by all client panels,
 * so every panel looks and behaves the same way.
 */
public final class UiFactory {

    private UiFactory() {
    }

    /** Read-only table with the given column names. */
    public static JTable createTable(String... columns) {
        return new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
    }

    /** Titled box: optional bar on top, scrollable table, optional bar below. */
    public static JPanel createTableSection(String title, JTable table,
                                            JComponent top, JComponent bottom) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));

        if (top != null) {
            panel.add(top, BorderLayout.NORTH);
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        if (bottom != null) {
            panel.add(bottom, BorderLayout.SOUTH);
        }
        return panel;
    }

    /** Label + text field + button; Enter in the field triggers the button. */
    public static JPanel createSearchBar(String label, JTextField field,
                                         JButton button) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel(label));
        bar.add(field);
        bar.add(button);
        field.addActionListener(e -> button.doClick());
        return bar;
    }

    /** Row of buttons, or null if there are none. */
    public static JPanel createButtonBar(JButton... buttons) {
        if (buttons == null || buttons.length == 0) {
            return null;
        }
        JPanel bar = new JPanel();
        for (JButton button : buttons) {
            bar.add(button);
        }
        return bar;
    }

    /** Replaces all rows of a table created with {@link #createTable}. */
    public static void replaceRows(JTable table, List<Object[]> rows) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        rows.forEach(model::addRow);
    }

    /** Error dialog that also shows the cause of a failed background task. */
    public static void showError(Component parent, String message,
                                 ExecutionException e) {
        Throwable cause = e.getCause() != null ? e.getCause() : e;
        JOptionPane.showMessageDialog(
                parent,
                message + "\n" + cause.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
