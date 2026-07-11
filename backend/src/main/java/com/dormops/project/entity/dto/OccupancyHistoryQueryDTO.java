package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 入居履歴一覧検索リクエストDTO。
 */
public class OccupancyHistoryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 社員ID（絞り込み条件）。
     */
    private Long employeeId;

    /**
     * 寮ID（絞り込み条件）。
     */
    private Long dormitoryId;

    /**
     * 在寮状況（2026-06-23追加）：0=在寮中（退寮日未設定）, 1=退寮済（退寮日設定済）。
     * 省略時は全件を対象とする。
     */
    private Integer status;

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
