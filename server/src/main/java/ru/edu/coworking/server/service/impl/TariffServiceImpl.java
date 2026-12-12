package ru.edu.coworking.server.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.TariffDto;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.TariffService;
import ru.edu.coworking.server.entity.TariffEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.TariffRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TariffServiceImpl implements TariffService {

    private final TariffRepository tariffRepository;

    public TariffServiceImpl(TariffRepository tariffRepository) {
        this.tariffRepository = tariffRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TariffDto> getAll() {
        return tariffRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TariffDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    public TariffDto create(TariffDto dto) {
        validate(dto);
        if (tariffRepository.existsByName(dto.getName().trim())) {
            throw new ValidationException("Тариф с названием «" + dto.getName().trim() + "» уже существует");
        }
        TariffEntity entity = new TariffEntity();
        apply(entity, dto);
        return DtoMapper.toDto(tariffRepository.save(entity));
    }

    @Override
    public TariffDto update(TariffDto dto) {
        TariffEntity entity = findOrFail(dto.getId());
        validate(dto);
        apply(entity, dto);
        return DtoMapper.toDto(tariffRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        TariffEntity entity = findOrFail(id);
        try {
            tariffRepository.delete(entity);
            tariffRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("тарифный план", ex);
        }
    }

    private TariffEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return tariffRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(TariffDto dto) {
        if (isBlank(dto.getName())) {
            throw new ValidationException("Поле «Название» не может быть пустым");
        }
        if (dto.getDiscountPercent() < 0 || dto.getDiscountPercent() > 100) {
            throw new ValidationException("Скидка должна быть в диапазоне от 0 до 100 процентов");
        }
    }

    private void apply(TariffEntity entity, TariffDto dto) {
        entity.setName(dto.getName().trim());
        entity.setDiscountPercent(dto.getDiscountPercent());
        entity.setDescription(dto.getDescription() == null ? null : dto.getDescription().trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
