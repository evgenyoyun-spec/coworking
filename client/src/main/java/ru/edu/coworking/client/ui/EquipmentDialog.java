package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.EquipmentDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.enums.EquipmentCondition;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.List;

public class EquipmentDialog extends FormDialog {

    private final EquipmentDto original;
    private final JTextField nameField = new JTextField(24);
    private final JTextField serialField = new JTextField(24);
    private final JComboBox<EquipmentCondition> conditionBox = new JComboBox<>(EquipmentCondition.values());
    private final JComboBox<WorkspaceDto> workspaceBox;

    public EquipmentDialog(Window owner, EquipmentDto original, List<WorkspaceDto> workspaces) {
        super(owner, original == null ? "Новое оборудование" : "Редактирование оборудования");
        this.original = original;
        this.workspaceBox = new JComboBox<>(workspaces.toArray(new WorkspaceDto[0]));

        addRow("Название:", nameField);
        addRow("Серийный номер:", serialField);
        addRow("Состояние:", conditionBox);
        addRow("Рабочее место:", workspaceBox);

        if (original != null) {
            nameField.setText(original.getName());
            serialField.setText(original.getSerialNumber());
            conditionBox.setSelectedItem(original.getCondition());
            selectWorkspace(original.getWorkspaceId());
        }
        finish();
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
        EquipmentDto dto = new EquipmentDto();
        dto.setId(original == null ? null : original.getId());
        dto.setName(nameField.getText());
        dto.setSerialNumber(serialField.getText());
        dto.setCondition((EquipmentCondition) conditionBox.getSelectedItem());
        WorkspaceDto workspace = (WorkspaceDto) workspaceBox.getSelectedItem();
        dto.setWorkspaceId(workspace == null ? null : workspace.getId());
        try {
            if (original == null) {
                ServiceLocator.equipment().create(dto);
            } else {
                ServiceLocator.equipment().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }
}
