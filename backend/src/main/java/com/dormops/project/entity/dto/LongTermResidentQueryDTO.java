package com.dormops.project.entity.dto;

import java.io.Serializable;

/**
 * 長期利用者一覧検索リクエストDTO。
 */
public class LongTermResidentQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 基準年数（デフォルト3）。
     */
    private Integer thresholdYears = 3;

    public Integer getThresholdYears() {
        return thresholdYears == null ? 3 : thresholdYears;
    }

    public void setThresholdYears(Integer thresholdYears) {
        this.thresholdYears = thresholdYears;
    }
}
