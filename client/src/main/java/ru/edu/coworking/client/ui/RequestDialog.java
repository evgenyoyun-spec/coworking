package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.MaintenanceRequestDto;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.enums.RequestStatus;

import javax.swing.JComboBox;
import javax.swing.JTextArea;
import java.awt.Window;
import java.util.List;

public class RequestDialog extends FormDialog {

    private final MaintenanceRequestDto original;
    private final JComboBox<UserDto> userBox;
    private final JComboBox<WorkspaceDto> workspaceBox;
    private final JTextArea descriptionArea = new JTextArea(4, 28);
    private final JComboBox<RequestStatus> statusBox = new JComboBox<>(RequestStatus.values());

    public RequestDialog(Window owner, MaintenanceRequestDto original, List<UserDto> users,
                         List<WorkspaceDto> workspaces) {
        super(owner, original == null ? "Новая заявка" : "Редактирование заявки");
        this.original = original;
        this.userBox = new JComboBox<>(users.toArray(new UserDto[0]));
        this.workspaceBox = new JComboBox<>(workspaces.toArray(new WorkspaceDto[0]));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        addRow("Пользователь:", userBox);
        addRow("Рабочее место:", workspaceBox);
        addRow("Описание:", descriptionArea);
        addRow("Статус:", statusBox);

        if (original != null) {
            selectUser(original.getUserId());
            selectWorkspace(original.getWorkspaceId());
            descriptionArea.setText(original.getDescription());
            statusBox.setSelectedItem(original.getStatus());
        } else {
            statusBox.setSelectedItem(RequestStatus.NEW);
        }
        finish();
    }

    private void selectUser(Long userId) {
        for (int i = 0; i < userBox.getItemCount(); i++) {
            if (userBox.getItemAt(i).getId().equals(userId)) {
                userBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectWorkspace(Long workspaceId) {
        for (int i = 0; i < workspaceBox.getItemCount(); i++) {
            if (workspaceBox.getItemAt(i).getId().equals(workspaceId)) {
                workspaceBox.setSelectedIndex(i);
                return;
            }
        }
    }

    @Override
    protected void save() {
        MaintenanceRequestDto dto = new MaintenanceRequestDto();
        dto.setId(original == null ? null : original.getId());
        UserDto user = (UserDto) userBox.getSelectedItem();
        WorkspaceDto workspace = (WorkspaceDto) workspaceBox.getSelectedItem();
        dto.setUserId(user == null ? null : user.getId());
        dto.setWorkspaceId(workspace == null ? null : workspace.getId());
        dto.setDescription(descriptionArea.getText());
        dto.setStatus((RequestStatus) statusBox.getSelectedItem());
        try {
            if (original == null) {
                ServiceLocator.requests().create(dto);
            } else {
                ServiceLocator.requests().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }
}
