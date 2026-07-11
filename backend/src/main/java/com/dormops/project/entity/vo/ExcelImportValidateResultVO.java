package com.dormops.project.entity.vo;

import java.io.Serializable;

/**
 * Excel取込検証結果VO。
 */
public class ExcelImportValidateResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ブロッキングエラーが0件か（E004のみの場合はtrue）。
     */
    private Boolean valid;

    /**
     * 検出した全エラー件数（E004含む）。
     */
    private Integer errorCount;

    /**
     * 検出した寮ブロック数。
     */
    private Integer blockCount;

    /**
     * 検出した部屋データ行数。
     */
    private Integer roomRowCount;

    public Boolean getValid() {
        return valid;
    }

    public void setValid(Boolean valid) {
        this.valid = valid;
    }

    public Integer getErrorCount() {
        return errorCount;
    }

    public void setErrorCount(Integer errorCount) {
        this.errorCount = errorCount;
    }

    public Integer getBlockCount() {
        return blockCount;
    }

    public void setBlockCount(Integer blockCount) {
        this.blockCount = blockCount;
    }

    public Integer getRoomRowCount() {
        return roomRowCount;
    }

    public void setRoomRowCount(Integer roomRowCount) {
        this.roomRowCount = roomRowCount;
    }
}
