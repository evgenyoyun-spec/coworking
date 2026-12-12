package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.UserDto;

import javax.swing.JButton;
import java.util.List;

public class UsersPanel extends CrudPanel<UserDto> {

    private final UserDto currentUser;
    private final JButton blockButton = new JButton("Заблокировать / Разблокировать");

    public UsersPanel(UserDto currentUser) {
        super(new String[]{"ID", "Логин", "ФИО", "Роль", "Заблокирован"});
        this.currentUser = currentUser;
        buttonPanel.add(blockButton);
        blockButton.addActionListener(e -> toggleBlocked());
        reload();
    }

    @Override
    protected List<UserDto> fetchRows() throws Exception {
        return ServiceLocator.users().getAll();
    }

    @Override
    protected Object[] toRow(UserDto item) {
        return new Object[]{item.getId(), item.getUsername(), item.getFullName(),
                item.getRole(), item.isBlocked() ? "Да" : "Нет"};
    }

    @Override
    protected void onAdd() {
        new UserDialog(owner(), null).setVisible(true);
        reload();
    }

    @Override
    protected void onEdit() {
        UserDto item = selected();
        if (item != null) {
            new UserDialog(owner(), item).setVisible(true);
            reload();
        }
    }

    @Override
    protected void onDelete() {
        UserDto item = selected();
        if (item == null) {
            return;
        }
        if (item.getId().equals(currentUser.getId())) {
            javax.swing.JOptionPane.showMessageDialog(this, "Нельзя удалить свою учетную запись",
                    "Ошибка", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!confirm("Удалить пользователя «" + item.getUsername() + "»?")) {
            return;
        }
        try {
            ServiceLocator.users().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }

    private void toggleBlocked() {
        UserDto item = selected();
        if (item == null) {
            return;
        }
        try {
            ServiceLocator.users().setBlocked(item.getId(), !item.isBlocked());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }
}
