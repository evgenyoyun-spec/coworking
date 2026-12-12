package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.BookingDto;
import ru.edu.coworking.common.dto.TariffDto;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.enums.Role;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;

public class BookingsPanel extends CrudPanel<BookingDto> {

    private static final SimpleDateFormat FORMAT = new SimpleDateFormat("dd.MM.yyyy HH:mm");

    private final UserDto currentUser;

    public BookingsPanel(UserDto currentUser) {
        super(new String[]{"ID", "Пользователь", "Рабочее место", "Тариф", "Начало", "Часов", "Статус"});
        this.currentUser = currentUser;
        reload();
    }

    @Override
    protected List<BookingDto> fetchRows() throws Exception {
        if (currentUser.getRole() == Role.ADMIN) {
            return ServiceLocator.bookings().getAll();
        }
        return ServiceLocator.bookings().getByUser(currentUser.getId());
    }

    @Override
    protected Object[] toRow(BookingDto item) {
        return new Object[]{item.getId(), item.getUserName(), item.getWorkspaceName(), item.getTariffName(),
                item.getStartTime() == null ? "" : FORMAT.format(item.getStartTime()),
                item.getHours(), item.getStatus()};
    }

    @Override
    protected void onAdd() {
        open(null);
    }

    @Override
    protected void onEdit() {
        BookingDto item = selected();
        if (item != null) {
            open(item);
        }
    }

    @Override
    protected void onDelete() {
        BookingDto item = selected();
        if (item == null || !confirm("Удалить бронирование №" + item.getId() + "?")) {
            return;
        }
        try {
            ServiceLocator.bookings().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }

    private void open(BookingDto item) {
        try {
            List<UserDto> users = currentUser.getRole() == Role.ADMIN
                    ? ServiceLocator.users().getAll()
                    : Collections.singletonList(currentUser);
            List<WorkspaceDto> workspaces = ServiceLocator.workspaces().getAll();
            List<TariffDto> tariffs = ServiceLocator.tariffs().getAll();
            new BookingDialog(owner(), item, users, workspaces, tariffs).setVisible(true);
            reload();
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
    }
}
