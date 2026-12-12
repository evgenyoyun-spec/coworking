package ru.edu.coworking.server.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.BookingDto;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.BookingService;
import ru.edu.coworking.server.entity.BookingEntity;
import ru.edu.coworking.server.entity.TariffEntity;
import ru.edu.coworking.server.entity.UserEntity;
import ru.edu.coworking.server.entity.WorkspaceEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.BookingRepository;
import ru.edu.coworking.server.repository.TariffRepository;
import ru.edu.coworking.server.repository.UserRepository;
import ru.edu.coworking.server.repository.WorkspaceRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final TariffRepository tariffRepository;

    public BookingServiceImpl(BookingRepository bookingRepository, UserRepository userRepository,
                              WorkspaceRepository workspaceRepository, TariffRepository tariffRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.tariffRepository = tariffRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDto> getAll() {
        return bookingRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingDto> getByUser(Long userId) {
        return bookingRepository.findByUserId(userId).stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookingDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    public BookingDto create(BookingDto dto) {
        validate(dto);
        BookingEntity entity = new BookingEntity();
        apply(entity, dto);
        return DtoMapper.toDto(bookingRepository.save(entity));
    }

    @Override
    public BookingDto update(BookingDto dto) {
        BookingEntity entity = findOrFail(dto.getId());
        validate(dto);
        apply(entity, dto);
        return DtoMapper.toDto(bookingRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        BookingEntity entity = findOrFail(id);
        try {
            bookingRepository.delete(entity);
            bookingRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("бронирование", ex);
        }
    }

    private BookingEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return bookingRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(BookingDto dto) {
        if (dto.getUserId() == null) {
            throw new ValidationException("Не выбран пользователь");
        }
        if (dto.getWorkspaceId() == null) {
            throw new ValidationException("Не выбрано рабочее место");
        }
        if (dto.getTariffId() == null) {
            throw new ValidationException("Не выбран тарифный план");
        }
        if (dto.getStartTime() == null) {
            throw new ValidationException("Не указано время начала бронирования");
        }
        if (dto.getHours() <= 0) {
            throw new ValidationException("Количество часов должно быть больше нуля");
        }
        if (dto.getStatus() == null) {
            throw new ValidationException("Не выбран статус бронирования");
        }
    }

    private void apply(BookingEntity entity, BookingDto dto) {
        UserEntity user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ValidationException("Выбранный пользователь не найден, обновите список"));
        WorkspaceEntity workspace = workspaceRepository.findById(dto.getWorkspaceId())
                .orElseThrow(() -> new ValidationException("Выбранное рабочее место не найдено, обновите список"));
        TariffEntity tariff = tariffRepository.findById(dto.getTariffId())
                .orElseThrow(() -> new ValidationException("Выбранный тариф не найден, обновите список"));
        entity.setUser(user);
        entity.setWorkspace(workspace);
        entity.setTariff(tariff);
        entity.setStartTime(DtoMapper.toLocalDateTime(dto.getStartTime()));
        entity.setHours(dto.getHours());
        entity.setStatus(dto.getStatus());
    }
}
