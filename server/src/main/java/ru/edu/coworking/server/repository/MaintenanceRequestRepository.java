package ru.edu.coworking.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.edu.coworking.server.entity.MaintenanceRequestEntity;

import java.util.List;

public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequestEntity, Long> {

    List<MaintenanceRequestEntity> findByUserId(Long userId);
}
