package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 操作ログ一覧検索リクエストDTO。
 */
public class OperationLogQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 操作種別（0=入退寮, 1=寮費決定, 2=備品処理）。
     */
    private Integer operationType;

    /**
     * 検索開始日（{@code yyyy-MM-dd}、2026-06-23追加）。
     * {@code createdAt}が当日0時以降のレコードを対象とする。
     */
    private String startDate;

    /**
     * 検索終了日（{@code yyyy-MM-dd}、2026-06-23追加）。
     * {@code createdAt}が当日23:59:59以前のレコードを対象とする。
     */
    private String endDate;

    public Integer getOperationType() {
        return operationType;
    }

    public void setOperationType(Integer operationType) {
        this.operationType = operationType;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}
