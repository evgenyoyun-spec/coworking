package ru.edu.coworking.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.edu.coworking.server.entity.LocationEntity;

public interface LocationRepository extends JpaRepository<LocationEntity, Long> {
}
