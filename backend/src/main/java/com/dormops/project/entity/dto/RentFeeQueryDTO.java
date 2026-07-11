package com.dormops.project.entity.dto;

import java.io.Serializable;

/**
 * 寮費一覧検索リクエストDTO。
 */
public class RentFeeQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 対象年月の範囲開始（絞り込み条件、例：2026-04。2026-06-25、06_課題一覧.md No.0059で
     * 単一の`targetYearMonth`からFrom/Toの範囲指定に変更。算定実行（{@code RentFeeCalculateDTO}）は
     * 本DTOとは独立した単一の対象年月を持つため、本変更による影響はない）。
     */
    private String fromYearMonth;

    /**
     * 対象年月の範囲終了（絞り込み条件、例：2026-06）。
     */
    private String toYearMonth;

    public String getFromYearMonth() {
        return fromYearMonth;
    }

    public void setFromYearMonth(String fromYearMonth) {
        this.fromYearMonth = fromYearMonth;
    }

    public String getToYearMonth() {
        return toYearMonth;
    }

    public void setToYearMonth(String toYearMonth) {
        this.toYearMonth = toYearMonth;
    }
}
