package ru.edu.coworking.client.net;

import com.caucho.hessian.client.HessianProxyFactory;
import ru.edu.coworking.common.service.BookingService;
import ru.edu.coworking.common.service.EquipmentService;
import ru.edu.coworking.common.service.LocationService;
import ru.edu.coworking.common.service.MaintenanceRequestService;
import ru.edu.coworking.common.service.TariffService;
import ru.edu.coworking.common.service.UserService;
import ru.edu.coworking.common.service.WorkspaceService;

import java.net.MalformedURLException;

public final class ServiceLocator {

    private static final String BASE_URL = System.getProperty("coworking.url", "http://localhost:8080");
    private static final HessianProxyFactory FACTORY = new HessianProxyFactory();

    private static final UserService USERS = create(UserService.class, "/UserService");
    private static final LocationService LOCATIONS = create(LocationService.class, "/LocationService");
    private static final WorkspaceService WORKSPACES = create(WorkspaceService.class, "/WorkspaceService");
    private static final TariffService TARIFFS = create(TariffService.class, "/TariffService");
    private static final BookingService BOOKINGS = create(BookingService.class, "/BookingService");
    private static final EquipmentService EQUIPMENT = create(EquipmentService.class, "/EquipmentService");
    private static final MaintenanceRequestService REQUESTS =
            create(MaintenanceRequestService.class, "/MaintenanceRequestService");

    private ServiceLocator() {
    }

    public static UserService users() {
        return USERS;
    }

    public static LocationService locations() {
        return LOCATIONS;
    }

    public static WorkspaceService workspaces() {
        return WORKSPACES;
    }

    public static TariffService tariffs() {
        return TARIFFS;
    }

    public static BookingService bookings() {
        return BOOKINGS;
    }

    public static EquipmentService equipment() {
        return EQUIPMENT;
    }

    public static MaintenanceRequestService requests() {
        return REQUESTS;
    }

    private static <T> T create(Class<T> type, String path) {
        try {
            return type.cast(FACTORY.create(type, BASE_URL + path));
        } catch (MalformedURLException ex) {
            throw new IllegalStateException("Неверный адрес сервера: " + BASE_URL + path, ex);
        }
    }
}
