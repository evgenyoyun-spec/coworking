package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.LocationDto;

import java.util.List;

public interface LocationService {

    List<LocationDto> getAll();

    LocationDto getById(Long id);

    LocationDto create(LocationDto location);

    LocationDto update(LocationDto location);

    void delete(Long id);
}
