package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.enums.Role;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Frame;

public class RegisterDialog extends JDialog {

    private final JTextField usernameField = new JTextField(18);
    private final JTextField fullNameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public RegisterDialog(Frame owner) {
        super(owner, "Регистрация", true);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        addRow(form, c, 0, "Логин:", usernameField);
        addRow(form, c, 1, "ФИО:", fullNameField);
        addRow(form, c, 2, "Пароль:", passwordField);

        JButton saveButton = new JButton("Зарегистрироваться");
        JButton cancelButton = new JButton("Отмена");
        saveButton.addActionListener(e -> register());
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelButton);
        buttons.add(saveButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private static void addRow(JPanel form, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    private void register() {
        UserDto dto = new UserDto();
        dto.setUsername(usernameField.getText());
        dto.setFullName(fullNameField.getText());
        dto.setPassword(new String(passwordField.getPassword()));
        dto.setRole(Role.USER);
        try {
            ServiceLocator.users().register(dto);
            JOptionPane.showMessageDialog(this, "Регистрация прошла успешно. Теперь можно войти.",
                    "Готово", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }
}
