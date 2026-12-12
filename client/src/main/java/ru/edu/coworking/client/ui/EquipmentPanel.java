package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.EquipmentDto;
import ru.edu.coworking.common.dto.WorkspaceDto;

import java.util.List;

public class EquipmentPanel extends CrudPanel<EquipmentDto> {

    public EquipmentPanel() {
        super(new String[]{"ID", "Название", "Серийный номер", "Состояние", "Рабочее место"});
        reload();
    }

    @Override
    protected List<EquipmentDto> fetchRows() throws Exception {
        return ServiceLocator.equipment().getAll();
    }

    @Override
    protected Object[] toRow(EquipmentDto item) {
        return new Object[]{item.getId(), item.getName(), item.getSerialNumber(),
                item.getCondition(), item.getWorkspaceName()};
    }

    @Override
    protected void onAdd() {
        open(null);
    }

    @Override
    protected void onEdit() {
        EquipmentDto item = selected();
        if (item != null) {
            open(item);
        }
    }

    @Override
    protected void onDelete() {
        EquipmentDto item = selected();
        if (item == null || !confirm("Удалить оборудование «" + item.getName() + "»?")) {
            return;
        }
        try {
            ServiceLocator.equipment().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }

    private void open(EquipmentDto item) {
        try {
            List<WorkspaceDto> workspaces = ServiceLocator.workspaces().getAll();
            new EquipmentDialog(owner(), item, workspaces).setVisible(true);
            reload();
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }
}
