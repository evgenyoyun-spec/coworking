package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.BookingDto;

import java.util.List;

public interface BookingService {

    List<BookingDto> getAll();

    List<BookingDto> getByUser(Long userId);

    BookingDto getById(Long id);

    BookingDto create(BookingDto booking);

    BookingDto update(BookingDto booking);

    void delete(Long id);
}
