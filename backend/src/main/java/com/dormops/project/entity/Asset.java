package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 備品エンティティ（{@code asset}テーブルに対応）。
 */
public class Asset implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 備品ID。
     */
    private Long id;

    /**
     * 備品名称（ベッド・机・椅子等）。
     */
    private String assetName;

    /**
     * 備品種別。
     */
    private String assetType;

    /**
     * 現在の状態：0=使用中, 1=保管中, 2=廃棄済。
     */
    private Integer status;

    /**
     * 現在の保管場所ID（保管中の場合に設定）。
     */
    private Long storageLocationId;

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

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getAssetType() {
        return assetType;
    }

    public void setAssetType(String assetType) {
        this.assetType = assetType;
    }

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
