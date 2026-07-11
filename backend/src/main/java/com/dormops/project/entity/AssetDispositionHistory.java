package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 備品処理履歴エンティティ（{@code asset_disposition_history}テーブルに対応）。
 */
public class AssetDispositionHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 履歴ID。
     */
    private Long id;

    /**
     * 備品ID。
     */
    private Long assetId;

    /**
     * 対応する退去イベント（入居履歴ID）。
     */
    private Long occupancyHistoryId;

    /**
     * 処理区分：0=廃棄, 1=保管, 2=次回利用。
     */
    private Integer dispositionType;

    /**
     * 保管場所ID（処理区分が「保管」の場合）。
     */
    private Long storageLocationId;

    /**
     * 処理日。
     */
    private LocalDate disposedAt;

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

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public Long getOccupancyHistoryId() {
        return occupancyHistoryId;
    }

    public void setOccupancyHistoryId(Long occupancyHistoryId) {
        this.occupancyHistoryId = occupancyHistoryId;
    }

    public Integer getDispositionType() {
        return dispositionType;
    }

    public void setDispositionType(Integer dispositionType) {
        this.dispositionType = dispositionType;
    }

    public Long getStorageLocationId() {
        return storageLocationId;
    }

    public void setStorageLocationId(Long storageLocationId) {
        this.storageLocationId = storageLocationId;
    }

    public LocalDate getDisposedAt() {
        return disposedAt;
    }

    public void setDisposedAt(LocalDate disposedAt) {
        this.disposedAt = disposedAt;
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
