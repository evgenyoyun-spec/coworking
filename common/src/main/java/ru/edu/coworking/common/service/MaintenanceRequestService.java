package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.MaintenanceRequestDto;

import java.util.List;

public interface MaintenanceRequestService {

    List<MaintenanceRequestDto> getAll();

    List<MaintenanceRequestDto> getByUser(Long userId);

    MaintenanceRequestDto getById(Long id);

    MaintenanceRequestDto create(MaintenanceRequestDto request);

    MaintenanceRequestDto update(MaintenanceRequestDto request);

    void delete(Long id);
}
