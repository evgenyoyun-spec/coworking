package ru.edu.coworking.client.ui;

import ru.edu.coworking.client.net.ServiceLocator;
import ru.edu.coworking.common.dto.TariffDto;

import java.util.List;

public class TariffsPanel extends CrudPanel<TariffDto> {

    public TariffsPanel() {
        super(new String[]{"ID", "Название", "Скидка, %", "Описание"});
        reload();
    }

    @Override
    protected List<TariffDto> fetchRows() throws Exception {
        return ServiceLocator.tariffs().getAll();
    }

    @Override
    protected Object[] toRow(TariffDto item) {
        return new Object[]{item.getId(), item.getName(), item.getDiscountPercent(), item.getDescription()};
    }

    @Override
    protected void onAdd() {
        new TariffDialog(owner(), null).setVisible(true);
        reload();
    }

    @Override
    protected void onEdit() {
        TariffDto item = selected();
        if (item != null) {
            new TariffDialog(owner(), item).setVisible(true);
            reload();
        }
    }

    @Override
    protected void onDelete() {
        TariffDto item = selected();
        if (item == null || !confirm("Удалить тариф «" + item.getName() + "»?")) {
            return;
        }
        try {
            ServiceLocator.tariffs().delete(item.getId());
        } catch (Exception ex) {
            ErrorHandler.show(this, ex);
        }
        reload();
    }
}
