package com.dormops.project.entity.vo;

import java.math.BigDecimal;

/**
 * 当月の応収寮費・入居者区分別内訳VO（S02ダッシュボード円グラフ用、2026-06-27追加）。
 */
public class MonthlyReceivableBreakdownVO {

    /**
     * 入居者区分（{@code employee.employee_type}、1〜5。{@link com.dormops.project.constant.EmployeeTypeConstant}参照）。
     */
    private Integer employeeType;

    /**
     * 当月の応収寮費合計（{@code room.daily_base_rent}×当月重複在籍日数のSUM）。
     */
    private BigDecimal amount;

    public Integer getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(Integer employeeType) {
        this.employeeType = employeeType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
