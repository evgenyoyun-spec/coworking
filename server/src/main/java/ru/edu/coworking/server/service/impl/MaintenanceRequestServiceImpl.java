package ru.edu.coworking.server.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.MaintenanceRequestDto;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.MaintenanceRequestService;
import ru.edu.coworking.server.entity.MaintenanceRequestEntity;
import ru.edu.coworking.server.entity.UserEntity;
import ru.edu.coworking.server.entity.WorkspaceEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.MaintenanceRequestRepository;
import ru.edu.coworking.server.repository.UserRepository;
import ru.edu.coworking.server.repository.WorkspaceRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MaintenanceRequestServiceImpl implements MaintenanceRequestService {

    private final MaintenanceRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;

    public MaintenanceRequestServiceImpl(MaintenanceRequestRepository requestRepository,
                                         UserRepository userRepository,
                                         WorkspaceRepository workspaceRepository) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> getAll() {
        return requestRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> getByUser(Long userId) {
        return requestRepository.findByUserId(userId).stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MaintenanceRequestDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    public MaintenanceRequestDto create(MaintenanceRequestDto dto) {
        validate(dto);
        MaintenanceRequestEntity entity = new MaintenanceRequestEntity();
        apply(entity, dto);
        return DtoMapper.toDto(requestRepository.save(entity));
    }

    @Override
    public MaintenanceRequestDto update(MaintenanceRequestDto dto) {
        MaintenanceRequestEntity entity = findOrFail(dto.getId());
        validate(dto);
        apply(entity, dto);
        return DtoMapper.toDto(requestRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        MaintenanceRequestEntity entity = findOrFail(id);
        try {
            requestRepository.delete(entity);
            requestRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("заявка на обслуживание", ex);
        }
    }

    private MaintenanceRequestEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return requestRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(MaintenanceRequestDto dto) {
        if (dto.getUserId() == null) {
            throw new ValidationException("Не выбран пользователь");
        }
        if (dto.getWorkspaceId() == null) {
            throw new ValidationException("Не выбрано рабочее место");
        }
        if (dto.getDescription() == null || dto.getDescription().trim().isEmpty()) {
            throw new ValidationException("Поле «Описание проблемы» не может быть пустым");
        }
        if (dto.getStatus() == null) {
            throw new ValidationException("Не выбран статус заявки");
        }
    }

    private void apply(MaintenanceRequestEntity entity, MaintenanceRequestDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ValidationException("Выбранный пользователь не найден, обновите список"));
        WorkspaceEntity workspace = workspaceRepository.findById(dto.getWorkspaceId())
                .orElseThrow(() -> new ValidationException("Выбранное рабочее место не найдено, обновите список"));
        entity.setUser(user);
        entity.setWorkspace(workspace);
        entity.setDescription(dto.getDescription().trim());
        entity.setStatus(dto.getStatus());
    }
}
