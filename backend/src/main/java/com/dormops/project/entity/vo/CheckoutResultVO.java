package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 退寮確定結果レスポンスVO。
 */
public class CheckoutResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入居履歴ID。
     */
    private Long occupancyHistoryId;

    public CheckoutResultVO() {
    }

    public CheckoutResultVO(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }
}
