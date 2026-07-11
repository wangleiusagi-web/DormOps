package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * Excel取込確定結果VO。
 */
public class ExcelImportConfirmResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer dormitoryCount;

    private Integer roomCount;

    private Integer employeeCount;

    private Integer occupancyHistoryCount;

    public ExcelImportConfirmResultVO() {
    }

    public ExcelImportConfirmResultVO(Integer dormitoryCount, Integer roomCount, Integer employeeCount, Integer occupancyHistoryCount) {
        this.dormitoryCount = dormitoryCount;
        this.roomCount = roomCount;
        this.employeeCount = employeeCount;
        this.occupancyHistoryCount = occupancyHistoryCount;
    }

    public Integer getDormitoryCount() {
        return dormitoryCount;
    }

    public void setDormitoryCount(Integer dormitoryCount) {
        this.dormitoryCount = dormitoryCount;
    }

    public Integer getRoomCount() {
        return roomCount;
    }

    public void setRoomCount(Integer roomCount) {
        this.roomCount = roomCount;
    }

    public Integer getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(Integer employeeCount) {
        this.employeeCount = employeeCount;
    }

    public Integer getOccupancyHistoryCount() {
        return occupancyHistoryCount;
    }

    public void setOccupancyHistoryCount(Integer occupancyHistoryCount) {
        this.occupancyHistoryCount = occupancyHistoryCount;
    }
}
