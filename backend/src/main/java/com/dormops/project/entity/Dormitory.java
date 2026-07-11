package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 寮エンティティ（{@code dormitory}テーブルに対応）。
 */
public class Dormitory implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 寮ID。
     */
    private Long id;

    /**
     * 寮名称（例：豊洲C寮）。
     */
    private String dormitoryName;

    /**
     * 住所。
     */
    private String address;

    /**
     * 間取り（例：3DK）。
     */
    private String layout;

    /**
     * 寮種別：1=男性寮, 2=女性寮。
     */
    private Integer dormitoryType;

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

    public String getDormitoryName() {
        return dormitoryName;
    }

    public void setDormitoryName(String dormitoryName) {
        this.dormitoryName = dormitoryName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getLayout() {
        return layout;
    }

    public void setLayout(String layout) {
        this.layout = layout;
    }

    public Integer getDormitoryType() {
        return dormitoryType;
    }

    public void setDormitoryType(Integer dormitoryType) {
        this.dormitoryType = dormitoryType;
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
