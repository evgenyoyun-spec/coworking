package ru.edu.coworking.common.dto;

import ru.edu.coworking.common.enums.EquipmentCondition;

import java.io.Serializable;

public class EquipmentDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String serialNumber;
    private EquipmentCondition condition;
    private Long workspaceId;
    private String workspaceName;

    public EquipmentDto() {
    }

    public EquipmentDto(Long id, String name, String serialNumber, EquipmentCondition condition,
                        Long workspaceId, String workspaceName) {
        this.id = id;
        this.name = name;
        this.serialNumber = serialNumber;
        this.condition = condition;
        this.workspaceId = workspaceId;
        this.workspaceName = workspaceName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public EquipmentCondition getCondition() {
        return condition;
    }

    public void setCondition(EquipmentCondition condition) {
        this.condition = condition;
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

    @Override
    public String toString() {
        return name;
    }
}
