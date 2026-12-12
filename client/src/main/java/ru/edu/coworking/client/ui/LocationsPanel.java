package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.LocationDto;

import java.util.List;

public class LocationsPanel extends CrudPanel<LocationDto> {

    public LocationsPanel() {
        super(new String[]{"ID", "Название", "Город", "Адрес", "Телефон"});
        reload();
    }

    @Override
    protected List<LocationDto> fetchRows() throws Exception {
        return ServiceLocator.locations().getAll();
    }

    @Override
    protected Object[] toRow(LocationDto item) {
        return new Object[]{item.getId(), item.getName(), item.getCity(), item.getAddress(), item.getPhone()};
    }

    @Override
    protected void onAdd() {
        new LocationDialog(owner(), null).setVisible(true);
        reload();
    }

    @Override
    protected void onEdit() {
        LocationDto item = selected();
        if (item != null) {
            new LocationDialog(owner(), item).setVisible(true);
            reload();
        }
    }

    @Override
    protected void onDelete() {
        LocationDto item = selected();
        if (item == null || !confirm("Удалить филиал «" + item.getName() + "»?")) {
            return;
        }
        try {
            ServiceLocator.locations().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }
}
