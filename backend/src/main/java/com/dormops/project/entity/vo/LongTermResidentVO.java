package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 長期利用者一覧レスポンスVO。
 */
public class LongTermResidentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 社員ID。
     */
    private Long employeeId;

    /**
     * 氏名。
     */
    private String employeeName;

    /**
     * 初めて寮を使用した入寮日。
     */
    private LocalDate firstDormitoryDate;

    /**
     * 現在日までの通算利用日数。
     */
    private Integer occupiedDays;

    /**
     * 現在の寮名称。
     */
    private String currentDormitoryName;

    /**
     * 現在の部屋名称。
     */
    private String currentRoomName;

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

    public LocalDate getFirstDormitoryDate() {
        return firstDormitoryDate;
    }

    public void setFirstDormitoryDate(LocalDate firstDormitoryDate) {
        this.firstDormitoryDate = firstDormitoryDate;
    }

    public Integer getOccupiedDays() {
        return occupiedDays;
    }

    public void setOccupiedDays(Integer occupiedDays) {
        this.occupiedDays = occupiedDays;
    }

    public String getCurrentDormitoryName() {
        return currentDormitoryName;
    }

    public void setCurrentDormitoryName(String currentDormitoryName) {
        this.currentDormitoryName = currentDormitoryName;
    }

    public String getCurrentRoomName() {
        return currentRoomName;
    }

    public void setCurrentRoomName(String currentRoomName) {
        this.currentRoomName = currentRoomName;
    }
}
