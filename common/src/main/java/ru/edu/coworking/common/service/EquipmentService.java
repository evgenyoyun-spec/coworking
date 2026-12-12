package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.EquipmentDto;

import java.util.List;

public interface EquipmentService {

    List<EquipmentDto> getAll();

    EquipmentDto getById(Long id);

    EquipmentDto create(EquipmentDto equipment);

    EquipmentDto update(EquipmentDto equipment);

    void delete(Long id);
}
