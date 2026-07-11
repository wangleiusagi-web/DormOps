package com.dormops.project.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 部屋エンティティ（{@code room}テーブルに対応）。
 */
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 部屋ID。
     */
    private Long id;

    /**
     * 寮ID。
     */
    private Long dormitoryId;

    /**
     * 部屋番号（寮単位の連番、1から開始。idとは別の表示専用項目。2026-06-23、06_課題一覧.md No.11で追加）。
     */
    private Integer roomNo;

    /**
     * 部屋名称（例：洋室／中和室）。
     */
    private String roomName;

    /**
     * 部屋面積（㎡）。
     */
    private BigDecimal area;

    /**
     * 定員（原則1）。
     */
    private Integer capacity;

    /**
     * 日額基準料金（円）。寮費算定（案A）の基礎値（2026-06-24、06_課題一覧.md No.0044で
     * 「月額基準料金」から改名。Excelサンプル金額は実際には日額であり、月額として日数で
     * 割る必要はなかったことが判明したため）。
     */
    private BigDecimal dailyBaseRent;

    /**
     * エアコン設置有無：0=無, 1=有。
     */
    private Integer hasAircon;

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

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public Integer getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(Integer roomNo) {
        this.roomNo = roomNo;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public BigDecimal getArea() {
        return area;
    }

    public void setArea(BigDecimal area) {
        this.area = area;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getDailyBaseRent() {
        return dailyBaseRent;
    }

    public void setDailyBaseRent(BigDecimal dailyBaseRent) {
        this.dailyBaseRent = dailyBaseRent;
    }

    public Integer getHasAircon() {
        return hasAircon;
    }

    public void setHasAircon(Integer hasAircon) {
        this.hasAircon = hasAircon;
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
