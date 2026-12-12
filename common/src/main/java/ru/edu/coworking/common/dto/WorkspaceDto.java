package ru.edu.coworking.common.dto;

import ru.edu.coworking.common.enums.WorkspaceType;

import java.io.Serializable;

public class WorkspaceDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private WorkspaceType type;
    private int capacity;
    private Double hourlyRate;
    private Long locationId;
    private String locationName;

    public WorkspaceDto() {
    }

    public WorkspaceDto(Long id, String name, WorkspaceType type, int capacity, Double hourlyRate,
                        Long locationId, String locationName) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.locationId = locationId;
        this.locationName = locationName;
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

    public WorkspaceType getType() {
        return type;
    }

    public void setType(WorkspaceType type) {
        this.type = type;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(Double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Long getLocationId() {
        return locationId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    @Override
    public String toString() {
        return name;
    }
}
