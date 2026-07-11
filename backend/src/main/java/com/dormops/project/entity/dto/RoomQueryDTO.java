package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 部屋一覧検索リクエストDTO。
 */
public class RoomQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID（絞り込み条件）。
     */
    private Long dormitoryId;

    public Long getDormitoryId() {
        return dormitoryId;
    }

    public void setDormitoryId(Long dormitoryId) {
        this.dormitoryId = dormitoryId;
    }
}
