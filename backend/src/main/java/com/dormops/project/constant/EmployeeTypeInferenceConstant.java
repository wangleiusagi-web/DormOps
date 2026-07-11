package com.dormops.project.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Excel取込時、「所属」列の値から入居者区分（{@code employee.employee_type}、1〜5）を
 * 解決するための定数クラス。05_Excel取込詳細仕様書.md 2章の確定事項に基づき、
 * 別途のマスタテーブルは設けずバックエンドの定数クラスで管理する。
 * いずれにも合致しない値は「その他」（{@link EmployeeTypeConstant#OTHER}）として取り込む
 * （2026-06-25、06_課題一覧.md No.0051でE005を廃止し、必ずいずれかの区分に解決される方式に変更）。
 */
public final class EmployeeTypeInferenceConstant {

    private EmployeeTypeInferenceConstant() {
    }

    private static final String CDXT_TEXT = "CDXT";

    private static final String SHENYANG_TEXT = "瀋陽";

    private static final String DALIAN_TEXT = "大連";

    /**
     * 日本社員（{@code employee_type=1}）と判定する所属表記リスト。
     * 「CDXT」は別区分（{@link EmployeeTypeConstant#CDXT}）のため含まない。
     */
    public static final Set<String> JAPANESE_STAFF_INDICATORS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "社員", "本社", "正社員", "日本社員"
    )));

    /**
     * 所属列の値から入居者区分を解決する。日本社員・CDXT・瀋陽・大連のいずれにも合致しない値は
     * 「その他」として取り込む（中国出張社員のうち瀋陽・大連以外の出身地、または未知の表記を含む）。
     */
    public static Integer resolveEmployeeType(String affiliation) {
        if (JAPANESE_STAFF_INDICATORS.contains(affiliation)) {
            return EmployeeTypeConstant.JAPANESE_STAFF;
        }
        if (CDXT_TEXT.equals(affiliation)) {
            return EmployeeTypeConstant.CDXT;
        }
        if (SHENYANG_TEXT.equals(affiliation)) {
            return EmployeeTypeConstant.SHENYANG;
        }
        if (DALIAN_TEXT.equals(affiliation)) {
            return EmployeeTypeConstant.DALIAN;
        }
        return EmployeeTypeConstant.OTHER;
    }
}
