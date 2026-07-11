package com.dormops.project.constant;

/**
 * 操作ログの操作種別定数クラス（{@code operation_log.operation_type}）。
 */
public final class OperationTypeConstant {

    private OperationTypeConstant() {
    }

    /**
     * 入退寮。
     */
    public static final Integer OCCUPANCY = 0;

    /**
     * 寮費決定。
     */
    public static final Integer RENT_FEE = 1;

    /**
     * 備品処理。
     */
    public static final Integer ASSET_DISPOSITION = 2;

    /**
     * Excel取込。
     */
    public static final Integer EXCEL_IMPORT = 3;
}
