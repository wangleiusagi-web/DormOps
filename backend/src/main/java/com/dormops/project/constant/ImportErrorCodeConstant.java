package com.dormops.project.constant;

/**
 * Excel取込エラーコード定数クラス（{@code import_error.error_code}）。
 * 05_Excel取込詳細仕様書.md 4章参照。
 */
public final class ImportErrorCodeConstant {

    private ImportErrorCodeConstant() {
    }

    /**
     * 必須項目が未入力（部屋詳細、入寮日）。
     */
    public static final String E001_REQUIRED_MISSING = "E001";

    /**
     * 日付として解釈できない値（赴任日、入寮日、退寮日、初めて寮を使用した入寮日）。
     */
    public static final String E002_INVALID_DATE = "E002";

    /**
     * 数値として解釈できない値（寮費）。
     */
    public static final String E003_INVALID_NUMBER = "E003";

    /**
     * E004・E005は廃止済み（2026-06-25）。
     * E004：旧版は「中国出張社員に初めて寮を使用した入寮日が設定されている」警告だったが、
     * ユーザーの判断により両入居者区分で有効な値として扱うこととなり、不整合ではなくなった（06_課題一覧.md No.0049）。
     * E005：旧版は「入居者区分が自動判定不能」エラーだったが、入居者区分を5値（日本社員／CDXT／
     * 瀋陽／大連／その他）に拡張し「その他」を受け皿としたことで、所属列の値は必ずいずれかに
     * 解決されるようになり、自動判定不能という状態自体が無くなった（06_課題一覧.md No.0051）。
     * 番号の欠落はそのまま維持する（既存のエラーコード体系の安定性を優先し、E006を繰り上げない）。
     */

    /**
     * 同一部屋・同一期間の重複（取込データ内部での重複）。
     */
    public static final String E006_DUPLICATE_ROOM_PERIOD = "E006";
}
