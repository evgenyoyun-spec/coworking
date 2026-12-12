package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.TariffDto;

import java.util.List;

public interface TariffService {

    List<TariffDto> getAll();

    TariffDto getById(Long id);

    TariffDto create(TariffDto tariff);

    TariffDto update(TariffDto tariff);

    void delete(Long id);
}
