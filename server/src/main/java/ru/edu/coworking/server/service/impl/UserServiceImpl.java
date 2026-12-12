package ru.edu.coworking.server.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.edu.coworking.common.dto.UserDto;
import ru.edu.coworking.common.enums.Role;
import ru.edu.coworking.common.exception.AuthenticationException;
import ru.edu.coworking.common.exception.ValidationException;
import ru.edu.coworking.common.service.UserService;
import ru.edu.coworking.server.entity.UserEntity;
import ru.edu.coworking.server.mapper.DtoMapper;
import ru.edu.coworking.server.repository.UserRepository;
import ru.edu.coworking.server.service.ExceptionTranslator;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto login(String username, String password) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException("Неверный логин или пароль"));
        if (!user.getPassword().equals(password)) {
            throw new AuthenticationException("Неверный логин или пароль");
        }
        if (user.isBlocked()) {
            throw new AuthenticationException("Ваш аккаунт заблокирован");
        }
        return DtoMapper.toDto(user);
    }

    @Override
    public UserDto register(UserDto dto) {
        dto.setRole(Role.USER);
        dto.setBlocked(false);
        return create(dto);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getById(Long id) {
        return DtoMapper.toDto(findOrFail(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAll() {
        return userRepository.findAll().stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    @Override
    public UserDto create(UserDto dto) {
        validate(dto, null);
        UserEntity entity = new UserEntity();
        apply(entity, dto);
        return DtoMapper.toDto(userRepository.save(entity));
    }

    @Override
    public UserDto update(UserDto dto) {
        UserEntity entity = findOrFail(dto.getId());
        validate(dto, dto.getId());
        apply(entity, dto);
        return DtoMapper.toDto(userRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        UserEntity entity = findOrFail(id);
        try {
            userRepository.delete(entity);
            userRepository.flush();
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw ExceptionTranslator.onDelete("пользователь", ex);
        }
    }

    @Override
    public UserDto updateProfile(Long userId, String fullName, String password) {
        UserEntity entity = findOrFail(userId);
        if (isBlank(fullName)) {
            throw new ValidationException("Поле «ФИО» не может быть пустым");
        }
        if (isBlank(password)) {
            throw new ValidationException("Поле «Пароль» не может быть пустым");
        }
        entity.setFullName(fullName.trim());
        entity.setPassword(password);
        return DtoMapper.toDto(userRepository.save(entity));
    }

    @Override
    public UserDto setBlocked(Long userId, boolean blocked) {
        UserEntity entity = findOrFail(userId);
        entity.setBlocked(blocked);
        return DtoMapper.toDto(userRepository.save(entity));
    }

    private UserEntity findOrFail(Long id) {
        if (id == null) {
            throw ExceptionTranslator.deletedByOther();
        }
        return userRepository.findById(id).orElseThrow(ExceptionTranslator::deletedByOther);
    }

    private void validate(UserDto dto, Long currentId) {
        if (isBlank(dto.getUsername())) {
            throw new ValidationException("Поле «Логин» не может быть пустым");
        }
        if (isBlank(dto.getPassword())) {
            throw new ValidationException("Поле «Пароль» не может быть пустым");
        }
        if (isBlank(dto.getFullName())) {
            throw new ValidationException("Поле «ФИО» не может быть пустым");
        }
        if (dto.getRole() == null) {
            throw new ValidationException("Не выбрана роль пользователя");
        }
        boolean duplicate = currentId == null
                ? userRepository.existsByUsername(dto.getUsername().trim())
                : userRepository.existsByUsernameAndIdNot(dto.getUsername().trim(), currentId);
        if (duplicate) {
            throw new ValidationException("Пользователь с логином «" + dto.getUsername().trim() + "» уже существует");
        }
    }

    private void apply(UserEntity entity, UserDto dto) {
        entity.setUsername(dto.getUsername().trim());
        entity.setPassword(dto.getPassword());
        entity.setFullName(dto.getFullName().trim());
        entity.setRole(dto.getRole());
        entity.setBlocked(dto.isBlocked());
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
