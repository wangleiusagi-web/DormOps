package com.dormops.project.constant;

/**
 * 寮費管理モジュールのメッセージ文言定数クラス。
 */
public final class RentFeeMessageConstant {

    private RentFeeMessageConstant() {
    }

    public static final String RENT_FEE_NOT_FOUND = "指定された寮費が見つかりません";

    public static final String ALREADY_CONFIRMED = "確定済みの寮費は変更できません。先に確定を解除してください";

    public static final String NOT_CONFIRMED_YET = "未確定の寮費は確定解除できません";

    /**
     * 寮費一括算定完了メッセージのフォーマット（算定件数・スキップ件数を埋め込む）。
     */
    public static final String CALCULATE_SUCCESS_FORMAT = "算定が完了しました（%d件、確定済みのためスキップ：%d件）";

    /**
     * 寮費確定完了メッセージのフォーマット（確定件数を埋め込む）。
     */
    public static final String CONFIRM_SUCCESS_FORMAT = "確定が完了しました（%d件）";

    /**
     * 寮費確定の操作ログ内容フォーマット（対象年月・金額・氏名を埋め込む）。
     */
    public static final String OPERATION_CONTENT_CONFIRM = "%s分 寮費確定：%s円（%s）";

    /**
     * 寮費確定解除の操作ログ内容フォーマット（対象年月・金額・氏名を埋め込む）。
     */
    public static final String OPERATION_CONTENT_UNLOCK = "%s分 寮費確定解除：%s円（%s）";
}
