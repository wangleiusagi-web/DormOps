package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * Excel取込アップロード結果VO。
 */
public class ExcelImportUploadResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long batchId;

    private String fileName;

    public ExcelImportUploadResultVO() {
    }

    public ExcelImportUploadResultVO(Long batchId, String fileName) {
        this.batchId = batchId;
        this.fileName = fileName;
    }

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
