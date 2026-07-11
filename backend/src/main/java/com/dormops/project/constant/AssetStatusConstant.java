package com.dormops.project.constant;

/**
 * 備品の現在の状態の列挙定数クラス（{@code asset.status}）。
 */
public final class AssetStatusConstant {

    private AssetStatusConstant() {
    }

    /** 使用中。 */
    public static final Integer IN_USE = 0;

    /** 保管中。 */
    public static final Integer IN_STORAGE = 1;

    /** 廃棄済。 */
    public static final Integer DISPOSED = 2;
}
