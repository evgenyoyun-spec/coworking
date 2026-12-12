package ru.edu.coworking.server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.remoting.caucho.HessianServiceExporter;
import ru.edu.coworking.common.service.BookingService;
import ru.edu.coworking.common.service.EquipmentService;
import ru.edu.coworking.common.service.LocationService;
import ru.edu.coworking.common.service.MaintenanceRequestService;
import ru.edu.coworking.common.service.TariffService;
import ru.edu.coworking.common.service.UserService;
import ru.edu.coworking.common.service.WorkspaceService;

@Configuration
public class HessianConfig {

    @Bean("/UserService")
    public HessianServiceExporter userServiceExporter(UserService service) {
        return exporter(service, UserService.class);
    }

    @Bean("/LocationService")
    public HessianServiceExporter locationServiceExporter(LocationService service) {
        return exporter(service, LocationService.class);
    }

    @Bean("/WorkspaceService")
    public HessianServiceExporter workspaceServiceExporter(WorkspaceService service) {
        return exporter(service, WorkspaceService.class);
    }

    @Bean("/TariffService")
    public HessianServiceExporter tariffServiceExporter(TariffService service) {
        return exporter(service, TariffService.class);
    }

    @Bean("/BookingService")
    public HessianServiceExporter bookingServiceExporter(BookingService service) {
        return exporter(service, BookingService.class);
    }

    @Bean("/EquipmentService")
    public HessianServiceExporter equipmentServiceExporter(EquipmentService service) {
        return exporter(service, EquipmentService.class);
    }

    @Bean("/MaintenanceRequestService")
    public HessianServiceExporter maintenanceRequestServiceExporter(MaintenanceRequestService service) {
        return exporter(service, MaintenanceRequestService.class);
    }

    private static <T> HessianServiceExporter exporter(T service, Class<T> type) {
        HessianServiceExporter exporter = new HessianServiceExporter();
        exporter.setService(service);
        exporter.setServiceInterface(type);
        return exporter;
    }
}
