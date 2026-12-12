package ru.edu.coworking.common.dto;

import ru.edu.coworking.common.enums.RequestStatus;

import java.io.Serializable;

public class MaintenanceRequestDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String userName;
    private Long workspaceId;
    private String workspaceName;
    private String description;
    private RequestStatus status;

    public MaintenanceRequestDto() {
    }

    public MaintenanceRequestDto(Long id, Long userId, String userName, Long workspaceId, String workspaceName,
                                 String description, RequestStatus status) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.workspaceId = workspaceId;
        this.workspaceName = workspaceName;
        this.description = description;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Long getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(Long workspaceId) {
        this.workspaceId = workspaceId;
    }

    public String getWorkspaceName() {
        return workspaceName;
    }

    public void setWorkspaceName(String workspaceName) {
        this.workspaceName = workspaceName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }
}
