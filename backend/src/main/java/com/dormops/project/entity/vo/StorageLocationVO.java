package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * 保管場所情報レスポンスVO。
 */
public class StorageLocationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 保管場所ID。
     */
    private Long id;

    /**
     * 名称。
     */
    private String locationName;

    /**
     * 備考。
     */
    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
