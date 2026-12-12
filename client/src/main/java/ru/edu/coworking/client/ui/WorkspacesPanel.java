package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.LocationDto;
import ru.edu.coworking.common.dto.WorkspaceDto;

import java.util.List;

public class WorkspacesPanel extends CrudPanel<WorkspaceDto> {

    public WorkspacesPanel() {
        super(new String[]{"ID", "Название", "Тип", "Вместимость", "Ставка, руб/час", "Филиал"});
        reload();
    }

    @Override
    protected List<WorkspaceDto> fetchRows() throws Exception {
        return ServiceLocator.workspaces().getAll();
    }

    @Override
    protected Object[] toRow(WorkspaceDto item) {
        return new Object[]{item.getId(), item.getName(), item.getType(), item.getCapacity(),
                item.getHourlyRate(), item.getLocationName()};
    }

    @Override
    protected void onAdd() {
        open(null);
    }

    @Override
    protected void onEdit() {
        WorkspaceDto item = selected();
        if (item != null) {
            open(item);
        }
    }

    @Override
    protected void onDelete() {
        WorkspaceDto item = selected();
        if (item == null || !confirm("Удалить рабочее место «" + item.getName() + "»?")) {
            return;
        }
        try {
            ServiceLocator.workspaces().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }

    private void open(WorkspaceDto item) {
        try {
            List<LocationDto> locations = ServiceLocator.locations().getAll();
            new WorkspaceDialog(owner(), item, locations).setVisible(true);
            reload();
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }
}
