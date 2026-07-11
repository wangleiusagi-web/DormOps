package com.dormops.project.constant;

/**
 * 共通メッセージ文言の定数クラス。
 * 各モジュール固有のメッセージはモジュールごとの定数クラスで管理し、
 * 複数モジュールで共有する汎用メッセージのみここに集約する。
 */
public final class CommonMessageConstant {

    private CommonMessageConstant() {
    }

    public static final String QUERY_SUCCESS = "取得に成功しました";

    public static final String CREATE_SUCCESS = "登録が完了しました";

    public static final String UPDATE_SUCCESS = "更新が完了しました";

    public static final String DELETE_SUCCESS = "削除が完了しました";

    public static final String DATA_NOT_FOUND = "対象データが見つかりません";

    public static final String PARAM_INVALID = "リクエストパラメータが不正です";
}
