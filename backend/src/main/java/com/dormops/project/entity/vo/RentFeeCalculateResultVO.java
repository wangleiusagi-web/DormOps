package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 寮費一括算定結果VO。
 */
public class RentFeeCalculateResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 算定した件数（新規算定・再算定の合計）。
     */
    private Integer calculatedCount;

    /**
     * 確定済みのため再算定をスキップした件数。
     */
    private Integer skippedCount;

    public RentFeeCalculateResultVO() {
    }

    public RentFeeCalculateResultVO(Integer calculatedCount, Integer skippedCount) {
        this.calculatedCount = calculatedCount;
        this.skippedCount = skippedCount;
    }

    public Integer getCalculatedCount() {
        return calculatedCount;
    }

    public void setCalculatedCount(Integer calculatedCount) {
        this.calculatedCount = calculatedCount;
    }

    public Integer getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(Integer skippedCount) {
        this.skippedCount = skippedCount;
    }
}
