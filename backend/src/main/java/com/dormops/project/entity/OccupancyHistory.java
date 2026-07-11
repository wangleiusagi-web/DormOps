package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入居履歴エンティティ（{@code occupancy_history}テーブルに対応）。
 */
public class OccupancyHistory implements Serializable {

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
     * 寮ID（検索効率化のための冗長保持）。
     */
    private Long dormitoryId;

    /**
     * 部屋ID。
     */
    private Long roomId;

    /**
     * 入寮日。
     */
    private LocalDate moveInDate;

    /**
     * 退寮日（在寮中はNULL）。
     */
    private LocalDate moveOutDate;

    /**
     * 退寮理由。
     */
    private String moveOutReason;

    /**
     * 作成日時。
     */
    private LocalDateTime createdAt;

    /**
     * 更新日時。
     */
    private LocalDateTime updatedAt;

    /**
     * 論理削除フラグ：0=有効, 1=削除済。
     */
    private Integer isDeleted;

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

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
