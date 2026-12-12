package ru.edu.coworking.server.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.enums.BookingStatus;
import ru.edu.coworking.common.enums.EquipmentCondition;
import ru.edu.coworking.common.enums.RequestStatus;
import ru.edu.coworking.common.enums.Role;
import ru.edu.coworking.common.enums.WorkspaceType;
import ru.edu.coworking.server.entity.BookingEntity;
import ru.edu.coworking.server.entity.EquipmentEntity;
import ru.edu.coworking.server.entity.LocationEntity;
import ru.edu.coworking.server.entity.MaintenanceRequestEntity;
import ru.edu.coworking.server.entity.TariffEntity;
import ru.edu.coworking.server.entity.UserEntity;
import ru.edu.coworking.server.entity.WorkspaceEntity;
import ru.edu.coworking.server.repository.BookingRepository;
import ru.edu.coworking.server.repository.EquipmentRepository;
import ru.edu.coworking.server.repository.LocationRepository;
import ru.edu.coworking.server.repository.MaintenanceRequestRepository;
import ru.edu.coworking.server.repository.TariffRepository;
import ru.edu.coworking.server.repository.UserRepository;
import ru.edu.coworking.server.repository.WorkspaceRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final WorkspaceRepository workspaceRepository;
    private final TariffRepository tariffRepository;
    private final BookingRepository bookingRepository;
    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRequestRepository requestRepository;

    public DataInitializer(UserRepository userRepository, LocationRepository locationRepository,
                           WorkspaceRepository workspaceRepository, TariffRepository tariffRepository,
                           BookingRepository bookingRepository, EquipmentRepository equipmentRepository,
                           MaintenanceRequestRepository requestRepository) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.workspaceRepository = workspaceRepository;
        this.tariffRepository = tariffRepository;
        this.bookingRepository = bookingRepository;
        this.equipmentRepository = equipmentRepository;
        this.requestRepository = requestRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        UserEntity admin = user("admin", "admin", "Администратор системы", Role.ADMIN);
        UserEntity user = user("user", "user", "Иван Петров", Role.USER);
        UserEntity blocked = user("blocked", "blocked", "Заблокированный пользователь", Role.USER);
        blocked.setBlocked(true);
        userRepository.save(admin);
        userRepository.save(user);
        userRepository.save(blocked);

        LocationEntity center = location("Центральный", "Москва", "ул. Тверская, 1", "+7 495 000-00-01");
        LocationEntity north = location("Северный", "Москва", "пр-т Мира, 45", "+7 495 000-00-02");
        locationRepository.save(center);
        locationRepository.save(north);

        WorkspaceEntity open = workspace("Open-space A", WorkspaceType.OPEN_SPACE, 12, "300.00", center);
        WorkspaceEntity meeting = workspace("Переговорная 1", WorkspaceType.MEETING_ROOM, 6, "800.00", center);
        WorkspaceEntity office = workspace("Кабинет 101", WorkspaceType.PRIVATE_OFFICE, 3, "500.00", north);
        workspaceRepository.save(open);
        workspaceRepository.save(meeting);
        workspaceRepository.save(office);

        TariffEntity basic = tariff("Базовый", 0, "Оплата по прайсу");
        TariffEntity student = tariff("Студенческий", 15, "Скидка 15% для студентов");
        TariffEntity monthly = tariff("Месячный", 25, "Скидка 25% при абонементе");
        tariffRepository.save(basic);
        tariffRepository.save(student);
        tariffRepository.save(monthly);

        bookingRepository.save(booking(user, meeting, student, LocalDateTime.now().plusDays(1), 2, BookingStatus.ACTIVE));
        bookingRepository.save(booking(user, open, basic, LocalDateTime.now().minusDays(3), 4, BookingStatus.COMPLETED));

        equipmentRepository.save(equipment("Проектор Epson", "EP-0001", EquipmentCondition.WORKING, meeting));
        equipmentRepository.save(equipment("Кресло эргономичное", "CH-0002", EquipmentCondition.BROKEN, open));

        requestRepository.save(request(user, open, "Не работает кондиционер", RequestStatus.NEW));
    }

    private UserEntity user(String username, String password, String fullName, Role role) {
        UserEntity u = new UserEntity();
        u.setUsername(username);
        u.setPassword(password);
        u.setFullName(fullName);
        u.setRole(role);
        u.setBlocked(false);
        return u;
    }

    private LocationEntity location(String name, String city, String address, String phone) {
        LocationEntity l = new LocationEntity();
        l.setName(name);
        l.setCity(city);
        l.setAddress(address);
        l.setPhone(phone);
        return l;
    }

    private WorkspaceEntity workspace(String name, WorkspaceType type, int capacity, String rate, LocationEntity loc) {
        WorkspaceEntity w = new WorkspaceEntity();
        w.setName(name);
        w.setType(type);
        w.setCapacity(capacity);
        w.setHourlyRate(new BigDecimal(rate));
        w.setLocation(loc);
        return w;
    }

    private TariffEntity tariff(String name, int discount, String description) {
        TariffEntity t = new TariffEntity();
        t.setName(name);
        t.setDiscountPercent(discount);
        t.setDescription(description);
        return t;
    }

    private BookingEntity booking(UserEntity user, WorkspaceEntity ws, TariffEntity tariff,
                                  LocalDateTime start, int hours, BookingStatus status) {
        BookingEntity b = new BookingEntity();
        b.setUser(user);
        b.setWorkspace(ws);
        b.setTariff(tariff);
        b.setStartTime(start);
        b.setHours(hours);
        b.setStatus(status);
        return b;
    }

    private EquipmentEntity equipment(String name, String serial, EquipmentCondition condition, WorkspaceEntity ws) {
        EquipmentEntity e = new EquipmentEntity();
        e.setName(name);
        e.setSerialNumber(serial);
        e.setCondition(condition);
        e.setWorkspace(ws);
        return e;
    }

    private MaintenanceRequestEntity request(UserEntity user, WorkspaceEntity ws, String description, RequestStatus status) {
        MaintenanceRequestEntity r = new MaintenanceRequestEntity();
        r.setUser(user);
        r.setWorkspace(ws);
        r.setDescription(description);
        r.setStatus(status);
        return r;
    }
}
