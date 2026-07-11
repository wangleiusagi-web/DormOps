package com.dormops.project.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Excel取込バッチエンティティ（{@code import_batch}テーブルに対応）。
 */
public class ImportBatch implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * バッチID。
     */
    private Long id;

    /**
     * ファイル名。
     */
    private String fileName;

    /**
     * 実行者。
     */
    private String operator;

    /**
     * 実行日時。
     */
    private LocalDateTime executedAt;

    /**
     * ステータス：0=検証中, 1=エラーあり, 2=確定済。
     */
    private Integer status;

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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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
