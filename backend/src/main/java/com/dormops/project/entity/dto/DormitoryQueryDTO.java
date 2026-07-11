package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 寮一覧検索リクエストDTO。
 */
public class DormitoryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 寮名称（部分一致）。
     */
    private String dormitoryName;

    /**
     * 寮種別（1=男性寮, 2=女性寮）。
     */
    private Integer dormitoryType;

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public Integer getDormitoryType() {
        return dormitoryType;
    }

    public void setDormitoryType(Integer dormitoryType) {
        this.dormitoryType = dormitoryType;
    }
}
