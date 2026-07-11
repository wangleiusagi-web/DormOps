package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 保管場所一覧検索リクエストDTO。
 */
public class StorageLocationQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 名称（部分一致、絞り込み条件）。
     */
    private String locationName;

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }
}
