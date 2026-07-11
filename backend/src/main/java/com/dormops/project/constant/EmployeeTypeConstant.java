package com.dormops.project.constant;

/**
 * 入居者区分の列挙定数クラス（{@code employee.employee_type}）。
 * 2026-06-25、06_課題一覧.md No.0051で2値（日本社員／中国出張社員）から5値に拡張。
 * Excelの実データ（所属列）で実際に観測された値の粒度に合わせ、中国出張社員側を出身地別に細分化した。
 */
public final class EmployeeTypeConstant {

    private EmployeeTypeConstant() {
    }

    /**
     * 日本社員。
     */
    public static final Integer JAPANESE_STAFF = 1;

    /**
     * CDXT（日本国内の支社・分社。本社ではないが日本社員を表す。06_課題一覧.md No.0050参照）。
     */
    public static final Integer CDXT = 2;

    /**
     * 瀋陽（中国出張社員）。
     */
    public static final Integer SHENYANG = 3;

    /**
     * 大連（中国出張社員）。
     */
    public static final Integer DALIAN = 4;

    /**
     * その他（上記以外の中国出張社員、または所属が不明な場合の受け皿）。
     */
    public static final Integer OTHER = 5;
}
