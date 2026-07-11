package com.dormops.project.entity.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 寮費一括算定リクエストDTO。
 */
public class RentFeeCalculateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 対象年月（例：2026-04）。
     */
    @NotNull(message = "対象年月を選択してください")
    @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "対象年月を選択してください")
    private String targetYearMonth;

    public String getTargetYearMonth() {
        return targetYearMonth;
    }

    public void setTargetYearMonth(String targetYearMonth) {
        this.targetYearMonth = targetYearMonth;
    }
}
