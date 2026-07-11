package com.dormops.project.constant;

/**
 * 統一レスポンスのステータスコード定数クラス。
 */
public final class ResultCodeConstant {

    private ResultCodeConstant() {
    }

    /**
     * 成功。
     */
    public static final Integer SUCCESS = 200;

    /**
     * 失敗（業務エラー）。
     */
    public static final Integer ERROR = 400;

    /**
     * 認証エラー（未ログイン・トークン不正・トークン失効）。
     */
    public static final Integer UNAUTHORIZED = 401;

    /**
     * 対象データが存在しない（リソース未検出）。
     */
    public static final Integer NOT_FOUND = 404;

    /**
     * サーバー内部エラー。
     */
    public static final Integer SERVER_ERROR = 500;

    /**
     * 成功時の既定メッセージ。
     */
    public static final String SUCCESS_MSG = "処理が完了しました";
}
