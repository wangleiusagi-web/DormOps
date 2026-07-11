package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 寮費情報レスポンスVO。
 */
public class RentFeeVO implements Serializable {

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
     * 氏名。
     */
    private String employeeName;

    /**
     * 寮名称（算定根拠となる入居履歴から結合）。
     */
    private String dormitoryName;

    /**
     * 部屋名称（同上）。
     */
    private String roomName;

    /**
     * 対象年月。
     */
    private String targetYearMonth;

    /**
     * 算出金額（円）。
     */
    private BigDecimal amount;

    /**
     * 算出根拠。
     */
    private String calculationBasis;

    /**
     * 確定ステータス：0=未確定, 1=確定。
     */
    private Integer status;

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
}
