package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 寮費確定結果VO。
 */
public class RentFeeConfirmResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 確定した件数。
     */
    private Integer confirmedCount;

    public RentFeeConfirmResultVO() {
    }

    public RentFeeConfirmResultVO(Integer confirmedCount) {
        this.confirmedCount = confirmedCount;
    }

    public Integer getConfirmedCount() {
        return confirmedCount;
    }

    public void setConfirmedCount(Integer confirmedCount) {
        this.confirmedCount = confirmedCount;
    }
}
