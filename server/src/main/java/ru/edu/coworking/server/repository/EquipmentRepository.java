package ru.edu.coworking.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.edu.coworking.server.entity.EquipmentEntity;

public interface EquipmentRepository extends JpaRepository<EquipmentEntity, Long> {
}
