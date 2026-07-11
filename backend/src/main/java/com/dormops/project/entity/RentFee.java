package com.dormops.project.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 寮費エンティティ（{@code rent_fee}テーブルに対応）。
 * 入居者から徴収する寮費を対象年月ごとに算定・確定する（02_業務ロジック詳細設計書.md 1節）。
 */
public class RentFee implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮費ID。
     */
    private Long id;

    /**
     * 社員ID。
     */
    private Long employeeId;

    /**
     * 入居履歴ID（算定根拠となる入居。同一社員・同一対象年月に複数の入居履歴がある場合は
     * 入寮日が最も新しいものを代表として保持する）。
     */
    private Long occupancyHistoryId;

    /**
     * 対象年月（例：2026-04）。
     */
    private String targetYearMonth;

    /**
     * 算出金額（円）。
     */
    private BigDecimal amount;

    /**
     * 算出根拠（部屋名称・日額基準料金・在籍日数）。
     */
    private String calculationBasis;

    /**
     * 確定ステータス：0=未確定, 1=確定。
     */
    private Integer status;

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

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }

    public String getTargetYearMonth() {
        return targetYearMonth;
    }

    public void setTargetYearMonth(String targetYearMonth) {
        this.targetYearMonth = targetYearMonth;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCalculationBasis() {
        return calculationBasis;
    }

    public void setCalculationBasis(String calculationBasis) {
        this.calculationBasis = calculationBasis;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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
