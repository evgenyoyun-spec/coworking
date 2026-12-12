package ru.edu.coworking.server.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.WorkspaceDto;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.WorkspaceService;
import ru.edu.coworking.server.entity.LocationEntity;
import ru.edu.coworking.server.entity.WorkspaceEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.LocationRepository;
import ru.edu.coworking.server.repository.WorkspaceRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkspaceServiceImpl implements WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final LocationRepository locationRepository;

    public WorkspaceServiceImpl(WorkspaceRepository workspaceRepository, LocationRepository locationRepository) {
        this.workspaceRepository = workspaceRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkspaceDto> getAll() {
        return workspaceRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public WorkspaceDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    public WorkspaceDto create(WorkspaceDto dto) {
        validate(dto);
        WorkspaceEntity entity = new WorkspaceEntity();
        apply(entity, dto);
        return DtoMapper.toDto(workspaceRepository.save(entity));
    }

    @Override
    public WorkspaceDto update(WorkspaceDto dto) {
        WorkspaceEntity entity = findOrFail(dto.getId());
        validate(dto);
        apply(entity, dto);
        return DtoMapper.toDto(workspaceRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        WorkspaceEntity entity = findOrFail(id);
        try {
            workspaceRepository.delete(entity);
            workspaceRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("рабочее место", ex);
        }
    }

    private WorkspaceEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return workspaceRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(WorkspaceDto dto) {
        if (isBlank(dto.getName())) {
            throw new ValidationException("Поле «Название» не может быть пустым");
        }
        if (dto.getType() == null) {
            throw new ValidationException("Не выбран тип рабочего места");
        }
        if (dto.getCapacity() <= 0) {
            throw new ValidationException("Вместимость должна быть больше нуля");
        }
        if (dto.getHourlyRate() == null || dto.getHourlyRate() < 0) {
            throw new ValidationException("Почасовая ставка должна быть неотрицательным числом");
        }
        if (dto.getLocationId() == null) {
            throw new ValidationException("Не выбран филиал");
        }
    }

    private void apply(WorkspaceEntity entity, WorkspaceDto dto) {
        LocationEntity location = locationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new ValidationException("Выбранный филиал не найден, обновите список"));
        entity.setName(dto.getName().trim());
        entity.setType(dto.getType());
        entity.setCapacity(dto.getCapacity());
        entity.setHourlyRate(DtoMapper.toMoney(dto.getHourlyRate()));
        entity.setLocation(location);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
