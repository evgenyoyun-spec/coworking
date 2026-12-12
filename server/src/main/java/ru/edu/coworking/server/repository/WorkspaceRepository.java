package ru.edu.coworking.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.edu.coworking.server.entity.WorkspaceEntity;

public interface WorkspaceRepository extends JpaRepository<WorkspaceEntity, Long> {
}
