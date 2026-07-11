package com.dormops.project.constant;

/**
 * Excel取込バッチのステータス列挙定数クラス（{@code import_batch.status}）。
 */
public final class ImportBatchStatusConstant {

    private ImportBatchStatusConstant() {
    }

    /**
     * 検証中。
     */
    public static final Integer VALIDATING = 0;

    /**
     * エラーあり。
     */
    public static final Integer HAS_ERROR = 1;

    /**
     * 確定済。
     */
    public static final Integer CONFIRMED = 2;
}
