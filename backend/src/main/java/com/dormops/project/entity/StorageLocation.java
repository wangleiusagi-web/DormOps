package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 保管場所エンティティ（{@code storage_location}テーブルに対応）。
 */
public class StorageLocation implements Serializable {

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

    /**
     * 作成日時。
     */
    private LocalDateTime createdAt;

    /**
     * 更新日時。
     */
    private LocalDateTime updatedAt;

    /**
     * 論理削除フラグ：0=有効, 1=削除済。
     */
    private Integer isDeleted;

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
