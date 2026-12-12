package ru.edu.coworking.server.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.EquipmentDto;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.EquipmentService;
import ru.edu.coworking.server.entity.EquipmentEntity;
import ru.edu.coworking.server.entity.WorkspaceEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.EquipmentRepository;
import ru.edu.coworking.server.repository.WorkspaceRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final WorkspaceRepository workspaceRepository;

    public EquipmentServiceImpl(EquipmentRepository equipmentRepository, WorkspaceRepository workspaceRepository) {
        this.equipmentRepository = equipmentRepository;
        this.workspaceRepository = workspaceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentDto> getAll() {
        return equipmentRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public EquipmentDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    public EquipmentDto create(EquipmentDto dto) {
        validate(dto);
        EquipmentEntity entity = new EquipmentEntity();
        apply(entity, dto);
        return DtoMapper.toDto(equipmentRepository.save(entity));
    }

    @Override
    public EquipmentDto update(EquipmentDto dto) {
        EquipmentEntity entity = findOrFail(dto.getId());
        validate(dto);
        apply(entity, dto);
        return DtoMapper.toDto(equipmentRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        EquipmentEntity entity = findOrFail(id);
        try {
            equipmentRepository.delete(entity);
            equipmentRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("оборудование", ex);
        }
    }

    private EquipmentEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return equipmentRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(EquipmentDto dto) {
        if (isBlank(dto.getName())) {
            throw new ValidationException("Поле «Название» не может быть пустым");
        }
        if (isBlank(dto.getSerialNumber())) {
            throw new ValidationException("Поле «Серийный номер» не может быть пустым");
        }
        if (dto.getCondition() == null) {
            throw new ValidationException("Не выбрано состояние оборудования");
        }
        if (dto.getWorkspaceId() == null) {
            throw new ValidationException("Не выбрано рабочее место");
        }
    }

    private void apply(EquipmentEntity entity, EquipmentDto dto) {
        WorkspaceEntity workspace = workspaceRepository.findById(dto.getWorkspaceId())
                .orElseThrow(() -> new ValidationException("Выбранное рабочее место не найдено, обновите список"));
        entity.setName(dto.getName().trim());
        entity.setSerialNumber(dto.getSerialNumber().trim());
        entity.setCondition(dto.getCondition());
        entity.setWorkspace(workspace);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
