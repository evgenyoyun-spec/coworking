package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.UserDto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class ProfilePanel extends JPanel {

    private final UserDto currentUser;
    private final JTextField usernameField = new JTextField(20);
    private final JTextField fullNameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public ProfilePanel(UserDto currentUser) {
        super(new FlowLayout(FlowLayout.LEFT, 16, 16));
        this.currentUser = currentUser;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Мой профиль"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        usernameField.setEditable(false);
        addRow(form, c, 0, "Логин:", usernameField);
        addRow(form, c, 1, "ФИО:", fullNameField);
        addRow(form, c, 2, "Новый пароль:", passwordField);

        JButton saveButton = new JButton("Сохранить");
        saveButton.addActionListener(e -> save());

        c.gridx = 1;
        c.gridy = 3;
        form.add(saveButton, c);

        add(form);
        loadFields();
    }

    private void loadFields() {
        usernameField.setText(currentUser.getUsername());
        fullNameField.setText(currentUser.getFullName());
        passwordField.setText(currentUser.getPassword());
    }

    private static void addRow(JPanel form, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    private void save() {
        String password = new String(passwordField.getPassword());
        try {
            UserDto updated = ServiceLocator.users().updateProfile(
                    currentUser.getId(), fullNameField.getText(), password);
            currentUser.setFullName(updated.getFullName());
            currentUser.setPassword(updated.getPassword());
            JOptionPane.showMessageDialog(this, "Профиль сохранён", "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }
}
