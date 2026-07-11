package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 寮コスト情報レスポンスVO。
 */
public class DormitoryCostVO implements Serializable {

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
     * 寮名称（結合表示用）。
     */
    private String dormitoryName;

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
     * 合計金額（円）。rent + managementFee + electricityFee + waterFee + otherFee
     * （null項目は0として加算。02_業務ロジック詳細設計書.md 7.3節）。
     */
    private BigDecimal totalAmount;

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

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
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

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
