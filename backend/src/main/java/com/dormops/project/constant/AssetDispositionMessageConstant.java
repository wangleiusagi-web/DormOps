package com.dormops.project.constant;

/**
 * 退去時備品処理モジュールのメッセージ文言定数クラス。
 */
public final class AssetDispositionMessageConstant {

    private AssetDispositionMessageConstant() {
    }

    public static final String OCCUPANCY_NOT_FOUND = "指定された入居履歴が見つかりません";

    public static final String STORAGE_LOCATION_REQUIRED = "保管場所を選択してください";

    /**
     * 備品処理の操作ログ内容フォーマット（処理区分名・備品名称を埋め込む）。
     */
    public static final String OPERATION_CONTENT_FORMAT = "%s処理：%s";
}
