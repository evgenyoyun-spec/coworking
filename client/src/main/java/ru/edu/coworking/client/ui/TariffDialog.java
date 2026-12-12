package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.TariffDto;
import ru.edu.coworking.common.exception.ValidationException;

import javax.swing.JTextField;
import java.awt.Window;

public class TariffDialog extends FormDialog {

    private final TariffDto original;
    private final JTextField nameField = new JTextField(24);
    private final JTextField discountField = new JTextField(8);
    private final JTextField descriptionField = new JTextField(24);

    public TariffDialog(Window owner, TariffDto original) {
        super(owner, original == null ? "Новый тариф" : "Редактирование тарифа");
        this.original = original;
        addRow("Название:", nameField);
        addRow("Скидка, %:", discountField);
        addRow("Описание:", descriptionField);
        if (original != null) {
            nameField.setText(original.getName());
            discountField.setText(String.valueOf(original.getDiscountPercent()));
            descriptionField.setText(original.getDescription());
        }
        finish();
    }

    @Override
    protected void save() {
        try {
            TariffDto dto = toDto();
            if (original == null) {
                ServiceLocator.tariffs().create(dto);
            } else {
                ServiceLocator.tariffs().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }

    private TariffDto toDto() {
        TariffDto dto = new TariffDto();
        dto.setId(original == null ? null : original.getId());
        dto.setName(nameField.getText());
        dto.setDiscountPercent(parseDiscount());
        dto.setDescription(descriptionField.getText());
        return dto;
    }

    private int parseDiscount() {
        try {
            return Integer.parseInt(discountField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Скидка должна быть целым числом");
        }
    }
}
