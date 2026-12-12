package ru.edu.coworking.server.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.LocationDto;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.LocationService;
import ru.edu.coworking.server.entity.LocationEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.LocationRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LocationServiceImpl implements LocationService {

    private final LocationRepository locationRepository;

    public LocationServiceImpl(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocationDto> getAll() {
        return locationRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public LocationDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    public LocationDto create(LocationDto dto) {
        validate(dto);
        LocationEntity entity = new LocationEntity();
        apply(entity, dto);
        return DtoMapper.toDto(locationRepository.save(entity));
    }

    @Override
    public LocationDto update(LocationDto dto) {
        LocationEntity entity = findOrFail(dto.getId());
        validate(dto);
        apply(entity, dto);
        return DtoMapper.toDto(locationRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        LocationEntity entity = findOrFail(id);
        try {
            locationRepository.delete(entity);
            locationRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("филиал", ex);
        }
    }

    private LocationEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return locationRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(LocationDto dto) {
        if (isBlank(dto.getName())) {
            throw new ValidationException("Поле «Название» не может быть пустым");
        }
        if (isBlank(dto.getCity())) {
            throw new ValidationException("Поле «Город» не может быть пустым");
        }
        if (isBlank(dto.getAddress())) {
            throw new ValidationException("Поле «Адрес» не может быть пустым");
        }
    }

    private void apply(LocationEntity entity, LocationDto dto) {
        entity.setName(dto.getName().trim());
        entity.setCity(dto.getCity().trim());
        entity.setAddress(dto.getAddress().trim());
        entity.setPhone(dto.getPhone() == null ? null : dto.getPhone().trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
