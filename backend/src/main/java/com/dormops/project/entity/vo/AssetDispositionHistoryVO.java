package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 備品処理履歴情報レスポンスVO。
 */
public class AssetDispositionHistoryVO implements Serializable {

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
     * 備品名称（結合表示用）。
     */
    private String assetName;

    /**
     * 対応する入居履歴ID。
     */
    private Long occupancyHistoryId;

    /**
     * 処理区分：0=廃棄, 1=保管, 2=次回利用。
     */
    private Integer dispositionType;

    /**
     * 保管場所ID。
     */
    private Long storageLocationId;

    /**
     * 保管場所名称（結合表示用、null可）。
     */
    private String storageLocationName;

    /**
     * 処理日。
     */
    private LocalDate disposedAt;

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

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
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

    public String getStorageLocationName() {
        return storageLocationName;
    }

    public void setStorageLocationName(String storageLocationName) {
        this.storageLocationName = storageLocationName;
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
}
