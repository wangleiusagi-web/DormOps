package com.dormops.project.entity.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 寮コスト新規登録・更新リクエストDTO。
 */
public class DormitoryCostSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID。
     */
    @NotNull(message = "寮を選択してください")
    private Long dormitoryId;

    /**
     * 対象年月（例：2026-04）。
     */
    @NotNull(message = "対象年月を選択してください")
    @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "対象年月を選択してください")
    private String targetYearMonth;

    /**
     * 家賃（円）。必須。
     */
    @NotNull(message = "家賃を入力してください")
    @DecimalMin(value = "0.00", message = "0以上の数値で入力してください")
    private BigDecimal rent;

    /**
     * 管理費（円）。任意。
     */
    @DecimalMin(value = "0.00", message = "0以上の数値で入力してください")
    private BigDecimal managementFee;

    /**
     * 電気費（円）。任意。
     */
    @DecimalMin(value = "0.00", message = "0以上の数値で入力してください")
    private BigDecimal electricityFee;

    /**
     * 水道費（円）。任意。
     */
    @DecimalMin(value = "0.00", message = "0以上の数値で入力してください")
    private BigDecimal waterFee;

    /**
     * その他費用（円）。任意。
     */
    @DecimalMin(value = "0.00", message = "0以上の数値で入力してください")
    private BigDecimal otherFee;

    /**
     * 備考。
     */
    @Size(max = 255, message = "255文字以内で入力してください")
    private String remark;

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
}
