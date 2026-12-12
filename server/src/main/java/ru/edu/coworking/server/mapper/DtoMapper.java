package ru.edu.coworking.server.mapper;

import ru.edu.coworking.common.dto.BookingDto;
import ru.edu.coworking.common.dto.EquipmentDto;
import ru.edu.coworking.common.dto.LocationDto;
import ru.edu.coworking.common.dto.MaintenanceRequestDto;
import ru.edu.coworking.common.dto.TariffDto;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.server.entity.BookingEntity;
import ru.edu.coworking.server.entity.EquipmentEntity;
import ru.edu.coworking.server.entity.LocationEntity;
import ru.edu.coworking.server.entity.MaintenanceRequestEntity;
import ru.edu.coworking.server.entity.TariffEntity;
import ru.edu.coworking.server.entity.UserEntity;
import ru.edu.coworking.server.entity.WorkspaceEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public final class DtoMapper {

    private static final ZoneId ZONE = ZoneId.systemDefault();

    private DtoMapper() {
    }

    public static UserDto toDto(UserEntity e) {
        return new UserDto(e.getId(), e.getUsername(), e.getPassword(), e.getFullName(), e.getRole(), e.isBlocked());
    }

    public static LocationDto toDto(LocationEntity e) {
        return new LocationDto(e.getId(), e.getName(), e.getCity(), e.getAddress(), e.getPhone());
    }

    public static WorkspaceDto toDto(WorkspaceEntity e) {
        Double rate = e.getHourlyRate() == null ? null : e.getHourlyRate().doubleValue();
        return new WorkspaceDto(e.getId(), e.getName(), e.getType(), e.getCapacity(), rate,
                e.getLocation().getId(), e.getLocation().getName());
    }

    public static TariffDto toDto(TariffEntity e) {
        return new TariffDto(e.getId(), e.getName(), e.getDiscountPercent(), e.getDescription());
    }

    public static BookingDto toDto(BookingEntity e) {
        Date start = e.getStartTime() == null ? null : Date.from(e.getStartTime().atZone(ZONE).toInstant());
        return new BookingDto(e.getId(),
                e.getUser().getId(), e.getUser().getFullName(),
                e.getWorkspace().getId(), e.getWorkspace().getName(),
                e.getTariff().getId(), e.getTariff().getName(),
                start, e.getHours(), e.getStatus());
    }

    public static EquipmentDto toDto(EquipmentEntity e) {
        return new EquipmentDto(e.getId(), e.getName(), e.getSerialNumber(), e.getCondition(),
                e.getWorkspace().getId(), e.getWorkspace().getName());
    }

    public static MaintenanceRequestDto toDto(MaintenanceRequestEntity e) {
        return new MaintenanceRequestDto(e.getId(),
                e.getUser().getId(), e.getUser().getFullName(),
                e.getWorkspace().getId(), e.getWorkspace().getName(),
                e.getDescription(), e.getStatus());
    }

    public static BigDecimal toMoney(Double value) {
        return value == null ? null : BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    public static LocalDateTime toLocalDateTime(Date value) {
        return value == null ? null : LocalDateTime.ofInstant(value.toInstant(), ZONE);
    }
}
