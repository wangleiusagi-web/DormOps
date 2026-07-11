package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 入寮登録結果レスポンスVO。
 */
public class OccupancySaveResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入居履歴ID。
     */
    private Long occupancyHistoryId;

    /**
     * 初めて寮を使用した入寮日（日本社員のみ、新規設定された場合のみ返却）。
     */
    private LocalDate firstDormitoryDate;

    public OccupancySaveResultVO() {
    }

    public OccupancySaveResultVO(Long occupancyHistoryId, LocalDate firstDormitoryDate) {
        this.occupancyHistoryId = occupancyHistoryId;
        this.firstDormitoryDate = firstDormitoryDate;
    }

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }

    public LocalDate getFirstDormitoryDate() {
        return firstDormitoryDate;
    }

    public void setFirstDormitoryDate(LocalDate firstDormitoryDate) {
        this.firstDormitoryDate = firstDormitoryDate;
    }
}
