package ru.edu.coworking.client.ui;

import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.enums.Role;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

public class MainFrame extends JFrame {

    private final UserDto currentUser;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(UserDto currentUser) {
        super("Coworking — " + currentUser.getFullName());
        this.currentUser = currentUser;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        buildTabs();
        add(tabs, BorderLayout.CENTER);
        setSize(1100, 700);
        setLocationRelativeTo(null);
    }

    private void buildTabs() {
        boolean admin = currentUser.getRole() == Role.ADMIN;
        if (admin) {
            tabs.addTab("Пользователи", new UsersPanel(currentUser));
        } else {
            tabs.addTab("Мой профиль", new ProfilePanel(currentUser));
        }
        tabs.addTab("Филиалы", new LocationsPanel());
        tabs.addTab("Рабочие места", new WorkspacesPanel());
        tabs.addTab("Тарифы", new TariffsPanel());
        tabs.addTab("Бронирования", new BookingsPanel(currentUser));
        tabs.addTab("Оборудование", new EquipmentPanel());
        tabs.addTab("Заявки", new RequestsPanel(currentUser));
    }
}
