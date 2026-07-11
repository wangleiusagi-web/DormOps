package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 入居履歴一覧レスポンスVO。
 */
public class OccupancyHistoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入居履歴ID。
     */
    private Long id;

    /**
     * 社員ID。
     */
    private Long employeeId;

    /**
     * 氏名（結合表示用）。
     */
    private String employeeName;

    /**
     * 寮ID。
     */
    private Long dormitoryId;

    /**
     * 寮名称（結合表示用）。
     */
    private String dormitoryName;

    /**
     * 部屋ID。
     */
    private Long roomId;

    /**
     * 部屋名称（結合表示用）。
     */
    private String roomName;

    /**
     * 入寮日。
     */
    private LocalDate moveInDate;

    /**
     * 退寮日（在寮中はnull）。
     */
    private LocalDate moveOutDate;

    /**
     * 退寮理由。
     */
    private String moveOutReason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public LocalDate getMoveInDate() {
        return moveInDate;
    }

    public void setMoveInDate(LocalDate moveInDate) {
        this.moveInDate = moveInDate;
    }

    public LocalDate getMoveOutDate() {
        return moveOutDate;
    }

    public void setMoveOutDate(LocalDate moveOutDate) {
        this.moveOutDate = moveOutDate;
    }

    public String getMoveOutReason() {
        return moveOutReason;
    }

    public void setMoveOutReason(String moveOutReason) {
        this.moveOutReason = moveOutReason;
    }
}
