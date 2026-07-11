package com.dormops.project.entity.dto;

import com.dormops.project.entity.common.PageQuery;

/**
 * 備品一覧検索リクエストDTO。
 */
public class AssetQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /**
     * 現在の状態（絞り込み条件、0=使用中, 1=保管中, 2=廃棄済）。S17は1（保管中）固定で呼び出す。
     */
    private Integer status;

    /**
     * 保管場所ID（絞り込み条件、S17で使用）。
     */
    private Long storageLocationId;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getStorageLocationId() {
        return storageLocationId;
    }

    public void setStorageLocationId(Long storageLocationId) {
        this.storageLocationId = storageLocationId;
    }
}
