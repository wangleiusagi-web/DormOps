package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * Excel取込エラー表示用VO（{@code import_error}のレスポンス表現。検証直後はid未設定で内部的にも使用する）。
 */
public class ExcelImportErrorVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Integer excelRowNumber;

    private String errorCode;

    private String fieldName;

    private String errorMessage;

    public ExcelImportErrorVO() {
    }

    public ExcelImportErrorVO(Integer excelRowNumber, String errorCode, String fieldName, String errorMessage) {
        this.excelRowNumber = excelRowNumber;
        this.errorCode = errorCode;
        this.fieldName = fieldName;
        this.errorMessage = errorMessage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getExcelRowNumber() {
        return excelRowNumber;
    }

    public void setExcelRowNumber(Integer excelRowNumber) {
        this.excelRowNumber = excelRowNumber;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
