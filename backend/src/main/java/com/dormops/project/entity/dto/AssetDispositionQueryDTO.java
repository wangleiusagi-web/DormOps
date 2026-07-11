package com.dormops.project.entity.dto;

import java.io.Serializable;

/**
 * 退去時備品処理状況取得リクエストDTO。
 */
public class AssetDispositionQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 対象の入居履歴ID。
     */
    private Long occupancyHistoryId;

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }
}
