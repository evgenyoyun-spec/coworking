package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.LocationDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.enums.WorkspaceType;
import ru.edu.coworking.common.exception.ValidationException;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.List;

public class WorkspaceDialog extends FormDialog {

    private final WorkspaceDto original;
    private final JTextField nameField = new JTextField(24);
    private final JComboBox<WorkspaceType> typeBox = new JComboBox<>(WorkspaceType.values());
    private final JTextField capacityField = new JTextField(8);
    private final JTextField rateField = new JTextField(8);
    private final JComboBox<LocationDto> locationBox;

    public WorkspaceDialog(Window owner, WorkspaceDto original, List<LocationDto> locations) {
        super(owner, original == null ? "Новое рабочее место" : "Редактирование рабочего места");
        this.original = original;
        this.locationBox = new JComboBox<>(locations.toArray(new LocationDto[0]));

        addRow("Название:", nameField);
        addRow("Тип:", typeBox);
        addRow("Вместимость:", capacityField);
        addRow("Ставка, руб/час:", rateField);
        addRow("Филиал:", locationBox);

        if (original != null) {
            nameField.setText(original.getName());
            typeBox.setSelectedItem(original.getType());
            capacityField.setText(String.valueOf(original.getCapacity()));
            rateField.setText(original.getHourlyRate() == null ? "" : String.valueOf(original.getHourlyRate()));
            selectLocation(original.getLocationId());
        }
        finish();
    }

    private void selectLocation(Long locationId) {
        for (int i = 0; i < locationBox.getItemCount(); i++) {
            if (locationBox.getItemAt(i).getId().equals(locationId)) {
                locationBox.setSelectedIndex(i);
                return;
            }
        }
    }

    @Override
    protected void save() {
        try {
            WorkspaceDto dto = toDto();
            if (original == null) {
                ServiceLocator.workspaces().create(dto);
            } else {
                ServiceLocator.workspaces().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }

    private WorkspaceDto toDto() {
        WorkspaceDto dto = new WorkspaceDto();
        dto.setId(original == null ? null : original.getId());
        dto.setName(nameField.getText());
        dto.setType((WorkspaceType) typeBox.getSelectedItem());
        dto.setCapacity(parseCapacity());
        dto.setHourlyRate(parseRate());
        LocationDto location = (LocationDto) locationBox.getSelectedItem();
        dto.setLocationId(location == null ? null : location.getId());
        return dto;
    }

    private int parseCapacity() {
        try {
            return Integer.parseInt(capacityField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Вместимость должна быть целым числом");
        }
    }

    private Double parseRate() {
        try {
            return Double.valueOf(rateField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new ValidationException("Ставка должна быть числом");
        }
    }
}
