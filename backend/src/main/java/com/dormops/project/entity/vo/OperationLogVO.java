package com.dormops.project.entity.vo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作ログレスポンスVO。
 */
public class OperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ログID。
     */
    private Long id;

    /**
     * 操作種別（0=入退寮, 1=寮費決定, 2=備品処理）。
     */
    private Integer operationType;

    /**
     * 対象テーブル名。
     */
    private String targetTable;

    /**
     * 対象データID。
     */
    private Long targetId;

    /**
     * 操作者。
     */
    private String operator;

    /**
     * 操作内容。
     */
    private String operationContent;

    /**
     * 作成日時（＝操作日時）。
     */
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getOperationType() {
        return operationType;
    }

    public void setOperationType(Integer operationType) {
        this.operationType = operationType;
    }

    public String getTargetTable() {
        return targetTable;
    }

    public void setTargetTable(String targetTable) {
        this.targetTable = targetTable;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getOperationContent() {
        return operationContent;
    }

    public void setOperationContent(String operationContent) {
        this.operationContent = operationContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
