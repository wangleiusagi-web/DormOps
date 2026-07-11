package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 備品情報レスポンスVO。
 */
public class AssetVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 備品ID。
     */
    private Long id;

    /**
     * 備品名称。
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
     * 現在の保管場所ID。
     */
    private Long storageLocationId;

    /**
     * 現在の保管場所名称（結合表示用、null可）。
     */
    private String storageLocationName;

    /**
     * 保管開始日（S17用の計算フィールド。直近のdisposition_type=1（保管）の処理日。
     * 保管中でない場合はnull。`asset_disposition_history`から算出する表示専用の値で、
     * DBの物理列ではない）。
     */
    private LocalDate storageStartDate;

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

    public String getStorageLocationName() {
        return storageLocationName;
    }

    public void setStorageLocationName(String storageLocationName) {
        this.storageLocationName = storageLocationName;
    }

    public LocalDate getStorageStartDate() {
        return storageStartDate;
    }

    public void setStorageStartDate(LocalDate storageStartDate) {
        this.storageStartDate = storageStartDate;
    }
}
