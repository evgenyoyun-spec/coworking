package ru.edu.coworking.common.service;

import ru.edu.coworking.common.dto.WorkspaceDto;

import java.util.List;

public interface WorkspaceService {

    List<WorkspaceDto> getAll();

    WorkspaceDto getById(Long id);

    WorkspaceDto create(WorkspaceDto workspace);

    WorkspaceDto update(WorkspaceDto workspace);

    void delete(Long id);
}
