package com.dormops.project.constant;

/**
 * 退去時備品処理区分の列挙定数クラス（{@code asset_disposition_history.disposition_type}）。
 */
public final class DispositionTypeConstant {

    private DispositionTypeConstant() {
    }

    /** 廃棄。 */
    public static final Integer DISPOSAL = 0;

    /** 保管。 */
    public static final Integer STORAGE = 1;

    /** 次回利用。 */
    public static final Integer NEXT_USE = 2;
}
