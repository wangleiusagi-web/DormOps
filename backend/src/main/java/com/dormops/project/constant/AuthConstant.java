package com.dormops.project.constant;

/**
 * 認証関連の定数クラス。
 */
public final class AuthConstant {

    private AuthConstant() {
    }

    /**
     * トークン送信用HTTPヘッダー名。
     */
    public static final String AUTHORIZATION_HEADER = "Authorization";

    /**
     * トークンのプレフィックス（{@code Authorization: Bearer {token}}）。
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Redisブラックリストのキー命名プレフィックス（プロジェクト名:モジュール名:業務名）。
     */
    public static final String BLACKLIST_KEY_PREFIX = "dormops:auth:blacklist:";

    /**
     * 認証エラーメッセージ：トークン未提供。
     */
    public static final String MSG_TOKEN_MISSING = "認証情報がありません。ログインしてください";

    /**
     * 認証エラーメッセージ：トークン不正・期限切れ。
     */
    public static final String MSG_TOKEN_INVALID = "認証情報が無効です。再度ログインしてください";

    /**
     * 認証エラーメッセージ：ログイン失敗。
     */
    public static final String MSG_LOGIN_FAILED = "ログインIDまたはパスワードが正しくありません";

    /**
     * 認証成功メッセージ。
     */
    public static final String MSG_LOGIN_SUCCESS = "ログインに成功しました";

    /**
     * ログアウト成功メッセージ。
     */
    public static final String MSG_LOGOUT_SUCCESS = "ログアウトしました";

    /**
     * Requestスコープに格納する管理者ユーザーID属性名。
     */
    public static final String REQUEST_ATTR_ADMIN_USER_ID = "adminUserId";
}
