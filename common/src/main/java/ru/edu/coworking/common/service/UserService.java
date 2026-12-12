package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.UserDto;

import java.util.List;

public interface UserService {

    UserDto login(String username, String password);

    UserDto register(UserDto user);

    UserDto getById(Long id);

    List<UserDto> getAll();

    UserDto create(UserDto user);

    UserDto update(UserDto user);

    void delete(Long id);

    UserDto updateProfile(Long userId, String fullName, String password);

    UserDto setBlocked(Long userId, boolean blocked);
}
