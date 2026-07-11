package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 対象年月と重複する入居履歴の1区間を表す内部集計用VO（寮費算定アルゴリズム専用、API非公開）。
 * 02_業務ロジック詳細設計書.md 1.2節のアルゴリズムにおける「該当レコード」1件分に対応する。
 */
public class OccupancySegmentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long occupancyHistoryId;

    private Long employeeId;

    private String employeeName;

    private String dormitoryName;

    private String roomName;

    private BigDecimal dailyBaseRent;

    private LocalDate moveInDate;

    /**
     * 対象年月との重複在籍日数。
     */
    private Integer occupiedDays;

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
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

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public BigDecimal getDailyBaseRent() {
        return dailyBaseRent;
    }

    public void setDailyBaseRent(BigDecimal dailyBaseRent) {
        this.dailyBaseRent = dailyBaseRent;
    }

    public LocalDate getMoveInDate() {
        return moveInDate;
    }

    public void setMoveInDate(LocalDate moveInDate) {
        this.moveInDate = moveInDate;
    }

    public Integer getOccupiedDays() {
        return occupiedDays;
    }

    public void setOccupiedDays(Integer occupiedDays) {
        this.occupiedDays = occupiedDays;
    }
}
