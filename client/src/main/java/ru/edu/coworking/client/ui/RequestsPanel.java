package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.MaintenanceRequestDto;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.enums.Role;

import java.util.Collections;
import java.util.List;

public class RequestsPanel extends CrudPanel<MaintenanceRequestDto> {

    private final UserDto currentUser;

    public RequestsPanel(UserDto currentUser) {
        super(new String[]{"ID", "Пользователь", "Рабочее место", "Описание", "Статус"});
        this.currentUser = currentUser;
        reload();
    }

    @Override
    protected List<MaintenanceRequestDto> fetchRows() throws Exception {
        if (currentUser.getRole() == Role.ADMIN) {
            return ServiceLocator.requests().getAll();
        }
        return ServiceLocator.requests().getByUser(currentUser.getId());
    }

    @Override
    protected Object[] toRow(MaintenanceRequestDto item) {
        return new Object[]{item.getId(), item.getUserName(), item.getWorkspaceName(),
                item.getDescription(), item.getStatus()};
    }

    @Override
    protected void onAdd() {
        open(null);
    }

    @Override
    protected void onEdit() {
        MaintenanceRequestDto item = selected();
        if (item != null) {
            open(item);
        }
    }

    @Override
    protected void onDelete() {
        MaintenanceRequestDto item = selected();
        if (item == null || !confirm("Удалить заявку №" + item.getId() + "?")) {
            return;
        }
        try {
            ServiceLocator.requests().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }

    private void open(MaintenanceRequestDto item) {
        try {
            List<UserDto> users = currentUser.getRole() == Role.ADMIN
                    ? ServiceLocator.users().getAll()
                    : Collections.singletonList(currentUser);
            List<WorkspaceDto> workspaces = ServiceLocator.workspaces().getAll();
            new RequestDialog(owner(), item, users, workspaces).setVisible(true);
            reload();
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }
}
