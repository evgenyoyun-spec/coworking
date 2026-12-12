package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.LocationDto;

import javax.swing.JTextField;
import java.awt.Window;

public class LocationDialog extends FormDialog {

    private final LocationDto original;
    private final JTextField nameField = new JTextField(24);
    private final JTextField cityField = new JTextField(24);
    private final JTextField addressField = new JTextField(24);
    private final JTextField phoneField = new JTextField(24);

    public LocationDialog(Window owner, LocationDto original) {
        super(owner, original == null ? "Новый филиал" : "Редактирование филиала");
        this.original = original;
        addRow("Название:", nameField);
        addRow("Город:", cityField);
        addRow("Адрес:", addressField);
        addRow("Телефон:", phoneField);
        if (original != null) {
            nameField.setText(original.getName());
            cityField.setText(original.getCity());
            addressField.setText(original.getAddress());
            phoneField.setText(original.getPhone());
        }
        finish();
    }

    @Override
    protected void save() {
        LocationDto dto = new LocationDto();
        dto.setId(original == null ? null : original.getId());
        dto.setName(nameField.getText());
        dto.setCity(cityField.getText());
        dto.setAddress(addressField.getText());
        dto.setPhone(phoneField.getText());
        try {
            if (original == null) {
                ServiceLocator.locations().create(dto);
            } else {
                ServiceLocator.locations().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }
}
