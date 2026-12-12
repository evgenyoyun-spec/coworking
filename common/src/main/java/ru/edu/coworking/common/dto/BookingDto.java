package ru.edu.coworking.common.dto;

import ru.edu.coworking.common.enums.BookingStatus;

import java.io.Serializable;
import java.util.Date;

public class BookingDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String userName;
    private Long workspaceId;
    private String workspaceName;
    private Long tariffId;
    private String tariffName;
    private Date startTime;
    private int hours;
    private BookingStatus status;

    public BookingDto() {
    }

    public BookingDto(Long id, Long userId, String userName, Long workspaceId, String workspaceName,
                      Long tariffId, String tariffName, Date startTime, int hours, BookingStatus status) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.workspaceId = workspaceId;
        this.workspaceName = workspaceName;
        this.tariffId = tariffId;
        this.tariffName = tariffName;
        this.startTime = startTime;
        this.hours = hours;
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

    public Long getTariffId() {
        return tariffId;
    }

    public void setTariffId(Long tariffId) {
        this.tariffId = tariffId;
    }

    public String getTariffName() {
        return tariffName;
    }

    public void setTariffName(String tariffName) {
        this.tariffName = tariffName;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public int getHours() {
        return hours;
    }

    public void setHours(int hours) {
        this.hours = hours;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
