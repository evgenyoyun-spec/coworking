package ru.edu.coworking.client.ui;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;

public abstract class CrudPanel<T> extends JPanel {

    protected final JTable table = new JTable();
    protected final DefaultTableModel model;
    protected final JButton refreshButton = new JButton("Обновить");
    protected final JButton addButton = new JButton("Добавить");
    protected final JButton editButton = new JButton("Редактировать");
    protected final JButton deleteButton = new JButton("Удалить");
    protected final JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private List<T> rows;

    protected CrudPanel(String[] columns) {
        super(new BorderLayout(8, 8));
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> reload());
        addButton.addActionListener(e -> onAdd());
        editButton.addActionListener(e -> onEdit());
        deleteButton.addActionListener(e -> onDelete());
    }

    protected abstract List<T> fetchRows() throws Exception;

    protected abstract Object[] toRow(T item);

    protected abstract void onAdd();

    protected abstract void onEdit();

    protected abstract void onDelete();

    public void reload() {
        try {
            rows = fetchRows();
            model.setRowCount(0);
            for (T item : rows) {
                model.addRow(toRow(item));
            }
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }

    protected T selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0 || rows == null) {
            JOptionPane.showMessageDialog(this, "Выберите строку в таблице", "Внимание", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return rows.get(modelRow);
    }

    protected Window owner() {
        return SwingUtilities.getWindowAncestor(this);
    }

    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Подтверждение",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
