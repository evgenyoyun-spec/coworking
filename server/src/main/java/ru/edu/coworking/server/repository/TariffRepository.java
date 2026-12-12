package ru.edu.coworking.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.edu.coworking.server.entity.TariffEntity;

public interface TariffRepository extends JpaRepository<TariffEntity, Long> {

    boolean existsByName(String name);
}
