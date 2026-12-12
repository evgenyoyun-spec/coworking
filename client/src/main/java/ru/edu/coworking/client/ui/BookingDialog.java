package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.BookingDto;
import ru.edu.coworking.common.dto.TariffDto;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.enums.BookingStatus;
import ru.edu.coworking.common.exception.ValidationException;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Window;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class BookingDialog extends FormDialog {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final BookingDto original;
    private final JComboBox<UserDto> userBox;
    private final JComboBox<WorkspaceDto> workspaceBox;
    private final JComboBox<TariffDto> tariffBox;
    private final JTextField startField = new JTextField(16);
    private final JTextField hoursField = new JTextField(6);
    private final JComboBox<BookingStatus> statusBox = new JComboBox<>(BookingStatus.values());

    public BookingDialog(Window owner, BookingDto original, List<UserDto> users,
                         List<WorkspaceDto> workspaces, List<TariffDto> tariffs) {
        super(owner, original == null ? "Новое бронирование" : "Редактирование бронирования");
        this.original = original;
        this.userBox = new JComboBox<>(users.toArray(new UserDto[0]));
        this.workspaceBox = new JComboBox<>(workspaces.toArray(new WorkspaceDto[0]));
        this.tariffBox = new JComboBox<>(tariffs.toArray(new TariffDto[0]));

        addRow("Пользователь:", userBox);
        addRow("Рабочее место:", workspaceBox);
        addRow("Тариф:", tariffBox);
        addRow("Начало (дд.мм.гггг чч:мм):", startField);
        addRow("Часов:", hoursField);
        addRow("Статус:", statusBox);

        if (original != null) {
            selectById(userBox, original.getUserId());
            selectById(workspaceBox, original.getWorkspaceId());
            selectById(tariffBox, original.getTariffId());
            startField.setText(FORMAT.format(original.getStartTime()));
            hoursField.setText(String.valueOf(original.getHours()));
            statusBox.setSelectedItem(original.getStatus());
        } else {
            startField.setText(FORMAT.format(new Date()));
            hoursField.setText("1");
            statusBox.setSelectedItem(BookingStatus.ACTIVE);
        }
        finish();
    }

    private static <T> void selectById(JComboBox<T> box, Long id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            Object item = box.getItemAt(i);
            Long itemId = item instanceof UserDto ? ((UserDto) item).getId()
                    : item instanceof WorkspaceDto ? ((WorkspaceDto) item).getId()
                    : ((TariffDto) item).getId();
            if (itemId.equals(id)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    @Override
    protected void save() {
        try {
            BookingDto dto = toDto();
            if (original == null) {
                ServiceLocator.bookings().create(dto);
            } else {
                ServiceLocator.bookings().update(dto);
            }
            dispose();
        } catch (Exception ex) {
            onSaveError(ex);
        }
    }

    private BookingDto toDto() {
        BookingDto dto = new BookingDto();
        dto.setId(original == null ? null : original.getId());
        UserDto user = (UserDto) userBox.getSelectedItem();
        WorkspaceDto workspace = (WorkspaceDto) workspaceBox.getSelectedItem();
        TariffDto tariff = (TariffDto) tariffBox.getSelectedItem();
        dto.setUserId(user == null ? null : user.getId());
        dto.setWorkspaceId(workspace == null ? null : workspace.getId());
        dto.setTariffId(tariff == null ? null : tariff.getId());
        dto.setStartTime(parseStart());
        dto.setHours(parseHours());
        dto.setStatus((BookingStatus) statusBox.getSelectedItem());
        return dto;
    }

    private Date parseStart() {
        try {
            return FORMAT.parse(startField.getText().trim());
        } catch (ParseException ex) {
            throw new ValidationException("Дата начала должна быть в формате дд.мм.гггг чч:мм");
        }
    }

    private int parseHours() {
        try {
            return Integer.parseInt(hoursField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException("Количество часов должно быть целым числом");
        }
    }
}
