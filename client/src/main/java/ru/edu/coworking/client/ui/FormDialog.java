package ru.edu.coworking.client.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

public abstract class FormDialog extends JDialog {

    protected final JPanel form = new JPanel(new GridBagLayout());
    private final GridBagConstraints c = new GridBagConstraints();
    private int row;

    protected FormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout(10, 10));

        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");
        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(saveButton);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    protected void addRow(String label, Component field) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(field, c);
        row++;
    }

    protected void finish() {
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(getOwner());
        setResizable(false);
    }

    protected void onSaveError(Exception ex) {
        ErrorHandler.show(this, ex);
        if (ErrorHandler.isDeletedByOther(ex)) {
            dispose();
        }
    }

    protected abstract void save();
}
