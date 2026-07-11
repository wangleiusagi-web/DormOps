package com.dormops.project.constant;

/**
 * Excel取込モジュールのメッセージ文言定数クラス。
 */
public final class ExcelImportMessageConstant {

    private ExcelImportMessageConstant() {
    }

    public static final String UPLOAD_SUCCESS = "アップロードに成功しました";

    public static final String FILE_REQUIRED = "ファイルを選択してください";

    public static final String FILE_EXTENSION_INVALID = ".xlsxファイルを選択してください";

    public static final String FILE_SAVE_FAILED = "ファイルの保存に失敗しました";

    public static final String FILE_PARSE_FAILED = "ファイルの解析に失敗しました。ファイル形式を確認してください";

    public static final String VALIDATE_SUCCESS = "検証が完了しました";

    public static final String BATCH_NOT_FOUND = "指定された取込バッチが見つかりません";

    public static final String ALREADY_CONFIRMED = "このバッチは確定済みです";

    public static final String CONFIRM_SUCCESS = "取込が完了しました";

    public static final String DORMITORY_TYPE_NOT_ASSIGNED = "寮種別が未設定のブロックがあります";

    public static final String UNRESOLVED_ERROR_REMAINING = "未解決のエラーが残っています。エラー一覧を確認してください";

    /**
     * E001：必須項目未入力（部屋詳細）。
     */
    public static final String ERROR_E001_ROOM_NAME_REQUIRED = "部屋詳細が未入力です";

    /**
     * E001：必須項目未入力（入寮日）。
     */
    public static final String ERROR_E001_MOVE_IN_DATE_REQUIRED = "入寮日が未入力です";

    /**
     * E003：寮費が未入力。
     */
    public static final String ERROR_E003_BLANK = "寮費が未入力です";

    /**
     * E002：日付として解釈できない値のフォーマット（入力値を埋め込む）。
     */
    public static final String ERROR_E002_FORMAT = "日付として解釈できない値です（入力値：%s）";

    /**
     * E003：数値として解釈できない値（寮費）のフォーマット（入力値を埋め込む）。
     */
    public static final String ERROR_E003_FORMAT = "寮費が数値として解釈できません（入力値：%s）";

    /**
     * E006：同一部屋・同一期間の重複のフォーマット（部屋名称を埋め込む）。
     */
    public static final String ERROR_E006_FORMAT = "同一部屋（%s）で期間が重複する行があります";

    /**
     * Excel取込確定の操作ログ内容フォーマット（ファイル名・各件数を埋め込む）。
     */
    public static final String OPERATION_CONTENT_CONFIRM_FORMAT =
            "Excel取込確定：%s（寮%d件、部屋%d件、入居者%d件、入居履歴%d件）";
}
