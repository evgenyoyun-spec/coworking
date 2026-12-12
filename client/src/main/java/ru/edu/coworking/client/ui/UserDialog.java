package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.enums.Role;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Window;

public class UserDialog extends FormDialog {

    private final UserDto original;
    private final JTextField usernameField = new JTextField(20);
    private final JTextField fullNameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JComboBox<Role> roleBox = new JComboBox<>(Role.values());
    private final JCheckBox blockedBox = new JCheckBox("Заблокирован");

    public UserDialog(Window owner, UserDto original) {
        super(owner, original == null ? "Новый пользователь" : "Редактирование пользователя");
        this.original = original;
        addRow("Логин:", usernameField);
        addRow("ФИО:", fullNameField);
        addRow("Пароль:", passwordField);
        addRow("Роль:", roleBox);
        addRow("", blockedBox);
        if (original != null) {
            usernameField.setText(original.getUsername());
            fullNameField.setText(original.getFullName());
            passwordField.setText(original.getPassword());
            roleBox.setSelectedItem(original.getRole());
            blockedBox.setSelected(original.isBlocked());
        } else {
            roleBox.setSelectedItem(Role.USER);
        }
        finish();
    }

    @Override
    protected void save() {
        UserDto dto = new UserDto();
        dto.setId(original == null ? null : original.getId());
        dto.setUsername(usernameField.getText());
        dto.setFullName(fullNameField.getText());
        dto.setPassword(new String(passwordField.getPassword()));
        dto.setRole((Role) roleBox.getSelectedItem());
        dto.setBlocked(blockedBox.isSelected());
        try {
            if (original == null) {
                ServiceLocator.users().create(dto);
            } else {
                ServiceLocator.users().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }
}
