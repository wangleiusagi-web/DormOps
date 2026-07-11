package com.dormops.project.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寮コストエンティティ（{@code dormitory_cost}テーブルに対応）。
 * 入居者から徴収する寮費（{@code rent_fee}）とは別に、会社が賃貸契約に基づき実際に支払う
 * コストを（寮＋対象年月）単位で管理する（2026-06-24、06_課題一覧.md No.0048で追加）。
 */
public class DormitoryCost implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮コストID。
     */
    private Long id;

    /**
     * 寮ID。
     */
    private Long dormitoryId;

    /**
     * 対象年月（例：2026-04）。
     */
    private String targetYearMonth;

    /**
     * 家賃（円）。
     */
    private BigDecimal rent;

    /**
     * 管理費（円）。
     */
    private BigDecimal managementFee;

    /**
     * 電気費（円）。
     */
    private BigDecimal electricityFee;

    /**
     * 水道費（円）。
     */
    private BigDecimal waterFee;

    /**
     * その他費用（円）。
     */
    private BigDecimal otherFee;

    /**
     * 備考。
     */
    private String remark;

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

    public String getTargetYearMonth() {
        return targetYearMonth;
    }

    public void setTargetYearMonth(String targetYearMonth) {
        this.targetYearMonth = targetYearMonth;
    }

    public BigDecimal getRent() {
        return rent;
    }

    public void setRent(BigDecimal rent) {
        this.rent = rent;
    }

    public BigDecimal getManagementFee() {
        return managementFee;
    }

    public void setManagementFee(BigDecimal managementFee) {
        this.managementFee = managementFee;
    }

    public BigDecimal getElectricityFee() {
        return electricityFee;
    }

    public void setElectricityFee(BigDecimal electricityFee) {
        this.electricityFee = electricityFee;
    }

    public BigDecimal getWaterFee() {
        return waterFee;
    }

    public void setWaterFee(BigDecimal waterFee) {
        this.waterFee = waterFee;
    }

    public BigDecimal getOtherFee() {
        return otherFee;
    }

    public void setOtherFee(BigDecimal otherFee) {
        this.otherFee = otherFee;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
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
